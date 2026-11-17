package com.utp.restacontrol.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utp.restacontrol.dto.ComprobanteRequest;
import com.utp.restacontrol.dto.ComprobanteResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Atencion;
import com.utp.restacontrol.model.Comprobante;
import com.utp.restacontrol.model.DetallePedido;
import com.utp.restacontrol.model.Pedido;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.AtencionRepository;
import com.utp.restacontrol.repository.ComprobanteRepository;
import com.utp.restacontrol.repository.DetallePedidoRepository;
import com.utp.restacontrol.repository.PedidoRepository;
import com.utp.restacontrol.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;

@Service
public class ComprobanteService {

    private static final BigDecimal FACTOR_IGV =
            new BigDecimal("1.18");

    private final ComprobanteRepository comprobanteRepository;
    private final AtencionRepository atencionRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager entityManager;

    public ComprobanteService(
            ComprobanteRepository comprobanteRepository,
            AtencionRepository atencionRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            UsuarioRepository usuarioRepository,
            EntityManager entityManager
    ) {
        this.comprobanteRepository = comprobanteRepository;
        this.atencionRepository = atencionRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public ComprobanteResponse cobrarMesa(ComprobanteRequest request) {

        if (request == null || request.idAtencion() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la atención que desea cobrar."
            );
        }

        // 1. Validar tipo de comprobante
        String tipoComprobante = validarTipo(
                request.tipoComprobante()
        );

        // 2. Validar método de pago
        String metodoPago = validarMetodo(
                request.metodoPago()
        );

        // 3. Bloquear atención durante el cobro
        Atencion atencion = atencionRepository
                .buscarPorIdParaCobrar(request.idAtencion())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "La atención no existe."
                        )
                );

        if (!"abierta".equals(normalizar(atencion.getEstado()))
                || atencion.getCierreEn() != null) {

            throw new IllegalArgumentException(
                    "La atención no está abierta para cobrar."
            );
        }

        if ("pagado".equals(normalizar(atencion.getEstadoPago()))) {
            throw new IllegalArgumentException(
                    "Esta atención ya se encuentra pagada."
            );
        }

        // 4. Verificar comprobantes anteriores
        boolean existeComprobante =
                comprobanteRepository
                        .existsByIdAtencionAndEstadoNotIgnoreCase(
                                atencion.getId(),
                                "Anulado"
                        );

        if (existeComprobante) {
            throw new IllegalArgumentException(
                    "La atención ya tiene un comprobante no anulado."
            );
        }

        // 5. Identificar usuario autenticado
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Debe iniciar sesión para cobrar."
            );
        }

        Usuario usuario = usuarioRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Usuario autenticado no encontrado."
                        )
                );

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "El usuario autenticado está inactivo."
            );
        }

        // 6. Consultar pedidos
        List<Pedido> pedidos = pedidoRepository
                .findByIdAtencionOrderByCreadoEnDesc(atencion.getId());

        if (pedidos.isEmpty()) {
            throw new IllegalArgumentException(
                    "No se puede cobrar una atención sin pedidos."
            );
        }

        // 7. Calcular total desde PostgreSQL
        BigDecimal total = BigDecimal.ZERO;
        boolean tieneDetalles = false;

        for (Pedido pedido : pedidos) {

            String estadoPedido = normalizar(pedido.getEstado());

            if ("anulado".equals(estadoPedido)
                    || "cancelado".equals(estadoPedido)) {
                continue;
            }

            List<DetallePedido> detalles =
                    detallePedidoRepository.findByIdPedido(
                            pedido.getId()
                    );

            for (DetallePedido detalle : detalles) {

                if (detalle.getCantidad() == null
                        || detalle.getCantidad() <= 0
                        || detalle.getPrecioUnit() == null) {
                    throw new IllegalArgumentException(
                            "Se encontró un detalle de pedido inválido."
                    );
                }

                BigDecimal descuento = detalle.getDescuento() != null
                        ? detalle.getDescuento()
                        : BigDecimal.ZERO;

                BigDecimal importe = detalle.getPrecioUnit()
                        .multiply(
                                BigDecimal.valueOf(detalle.getCantidad())
                        )
                        .subtract(descuento);

                if (importe.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException(
                            "Un detalle tiene un importe negativo."
                    );
                }

                total = total.add(importe);
                tieneDetalles = true;
            }
        }

        if (!tieneDetalles
                || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "La atención no tiene un importe válido para cobrar."
            );
        }

        total = total.setScale(2, RoundingMode.HALF_UP);

        // 8. Desglosar IGV incluido en los precios
        BigDecimal subtotal = total.divide(
                FACTOR_IGV,
                2,
                RoundingMode.HALF_UP
        );

        BigDecimal igv = total.subtract(subtotal);

        // 9. Crear comprobante
        Comprobante comprobante = new Comprobante();

        comprobante.setIdAtencion(atencion.getId());
        comprobante.setTipoComprobante(tipoComprobante);
        comprobante.setMontoSubtotal(subtotal);
        comprobante.setMontoIgv(igv);
        comprobante.setMontoDescuento(BigDecimal.ZERO);
        comprobante.setMontoTotal(total);
        comprobante.setMetodoPago(metodoPago);
        comprobante.setEstado("Emitido");
        comprobante.setEmitidoPor(usuario.getId());

        Comprobante guardado =
                comprobanteRepository.saveAndFlush(comprobante);

        entityManager.refresh(guardado);

        // 10. Cerrar atención
        atencion.setEstado("Cerrada");
        atencion.setEstadoPago("Pagado");
        atencion.setTotalPagado(total);
        atencion.setCierreEn(LocalDateTime.now());
        atencion.setFechaActualizacion(LocalDateTime.now());

        atencionRepository.saveAndFlush(atencion);

        // 11. Respuesta
        return new ComprobanteResponse(
                guardado.getId(),
                guardado.getNumeroComprobante(),
                guardado.getIdAtencion(),
                guardado.getTipoComprobante(),
                guardado.getMetodoPago(),
                guardado.getMontoSubtotal(),
                guardado.getMontoIgv(),
                guardado.getMontoDescuento(),
                guardado.getMontoTotal(),
                guardado.getEstado(),
                guardado.getFechaEmision()
        );
    }

    private String validarTipo(String valor) {

        return switch (normalizar(valor)) {
            case "boleta" -> "Boleta";
            case "factura" -> "Factura";
            default -> throw new IllegalArgumentException(
                    "Tipo de comprobante inválido. Use Boleta o Factura."
            );
        };
    }

    private String validarMetodo(String valor) {

        return switch (normalizar(valor)) {
            case "efectivo" -> "Efectivo";
            case "yape" -> "Yape";
            case "plin" -> "Plin";
            case "tarjeta" -> "Tarjeta";
            default -> throw new IllegalArgumentException(
                    "Método de pago inválido."
            );
        };
    }

    private String normalizar(String valor) {

        return valor == null
                ? ""
                : valor.trim().toLowerCase(Locale.ROOT);
    }
}