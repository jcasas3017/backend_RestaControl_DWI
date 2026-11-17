package com.utp.restacontrol.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utp.restacontrol.dto.PedidoDetalleRequest;
import com.utp.restacontrol.dto.PedidoDetalleResponse;
import com.utp.restacontrol.dto.PedidoRequest;
import com.utp.restacontrol.dto.PedidoResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.model.Atencion;
import com.utp.restacontrol.model.DetallePedido;
import com.utp.restacontrol.model.Pedido;
import com.utp.restacontrol.model.Plato;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.repository.AtencionRepository;
import com.utp.restacontrol.repository.DetallePedidoRepository;
import com.utp.restacontrol.repository.PedidoRepository;
import com.utp.restacontrol.repository.PlatoRepository;
import com.utp.restacontrol.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final AtencionRepository atencionRepository;
    private final PlatoRepository platoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager entityManager;

    public PedidoService(
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            AtencionRepository atencionRepository,
            PlatoRepository platoRepository,
            UsuarioRepository usuarioRepository,
            EntityManager entityManager
    ) {
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.atencionRepository = atencionRepository;
        this.platoRepository = platoRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public PedidoResponse registrarPedido(PedidoRequest request) {

        if (request == null
                || request.idAtencion() == null
                || request.detalles() == null
                || request.detalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe indicar una atención y al menos un plato."
            );
        }

        // 1. Validar atención
        // Bloquear la atención para evitar registrar pedidos
        // mientras otro usuario está procesando el cobro.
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
                    "Solo se pueden registrar pedidos en atenciones abiertas."
            );
        }

        // 2. Identificar al usuario autenticado
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new org.springframework.security.authentication
                    .AuthenticationCredentialsNotFoundException(
                            "Debe iniciar sesión para registrar pedidos."
                    );
        }

        Usuario usuario = usuarioRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "El usuario autenticado no existe."
                        )
                );

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "El usuario autenticado está inactivo."
            );
        }

        // 3. Validar todos los platos antes de guardar
        record ItemValidado(
                Plato plato,
                Integer cantidad,
                String observaciones
        ) {}

        List<ItemValidado> items = new ArrayList<>();

        for (PedidoDetalleRequest detalle : request.detalles()) {

            if (detalle == null
                    || detalle.idPlato() == null
                    || detalle.cantidad() == null
                    || detalle.cantidad() <= 0) {
                throw new IllegalArgumentException(
                        "Todos los platos deben tener una cantidad mayor a cero."
                );
            }

            Plato plato = platoRepository.findById(detalle.idPlato())
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "Uno de los platos no existe."
                            )
                    );

            if (!Boolean.TRUE.equals(plato.getActivo())
                    || !Boolean.TRUE.equals(plato.getDisponible())) {
                throw new IllegalArgumentException(
                        "El plato " + plato.getNombre()
                                + " no está disponible."
                );
            }

            if (plato.getPrecio() == null
                    || plato.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El plato " + plato.getNombre()
                                + " tiene un precio inválido."
                );
            }

            items.add(new ItemValidado(
                    plato,
                    detalle.cantidad(),
                    detalle.observaciones()
            ));
        }

        // 4. Crear pedido
        Pedido pedido = new Pedido();
        pedido.setIdAtencion(atencion.getId());
        pedido.setCreadoPor(usuario.getId());
        pedido.setEstado("Pendiente");
        pedido.setNotas(request.notas());

        Pedido pedidoGuardado = pedidoRepository.saveAndFlush(pedido);
        entityManager.refresh(pedidoGuardado);

        // 5. Crear detalles
        List<PedidoDetalleResponse> respuestas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemValidado item : items) {

            DetallePedido detalle = new DetallePedido();

            detalle.setIdPedido(pedidoGuardado.getId());
            detalle.setIdPlato(item.plato().getId());
            detalle.setIdProducto(null);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnit(item.plato().getPrecio());
            detalle.setDescuento(BigDecimal.ZERO);
            detalle.setTipoItem("plato");
            detalle.setEstadoCocina("pendiente");
            detalle.setObservaciones(item.observaciones());

            DetallePedido guardado =
                    detallePedidoRepository.saveAndFlush(detalle);

            BigDecimal subtotal = item.plato().getPrecio()
                    .multiply(BigDecimal.valueOf(item.cantidad()));

            total = total.add(subtotal);

            respuestas.add(new PedidoDetalleResponse(
                    guardado.getId(),
                    item.plato().getId(),
                    item.plato().getNombre(),
                    item.cantidad(),
                    item.plato().getPrecio(),
                    subtotal,
                    guardado.getEstadoCocina()
            ));
        }

        return new PedidoResponse(
                pedidoGuardado.getId(),
                pedidoGuardado.getCodigo(),
                pedidoGuardado.getIdAtencion(),
                pedidoGuardado.getEstado(),
                pedidoGuardado.getCreadoEn(),
                total,
                respuestas
        );
    }
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorAtencion(UUID idAtencion) {

        if (!atencionRepository.existsById(idAtencion)) {
            throw new RecursoNoEncontradoException(
                    "La atención no existe."
            );
        }

        List<Pedido> pedidos = pedidoRepository
                .findByIdAtencionOrderByCreadoEnDesc(idAtencion);

        List<PedidoResponse> resultado = new ArrayList<>();

        for (Pedido pedido : pedidos) {

            List<DetallePedido> detalles = detallePedidoRepository
                    .findByIdPedido(pedido.getId());

            List<PedidoDetalleResponse> respuestas = new ArrayList<>();

            BigDecimal total = BigDecimal.ZERO;

            for (DetallePedido detalle : detalles) {

                Plato plato = platoRepository
                        .findById(detalle.getIdPlato())
                        .orElse(null);

                String nombrePlato = plato != null
                        ? plato.getNombre()
                        : "Plato no encontrado";

                BigDecimal subtotal = detalle.getPrecioUnit()
                        .multiply(
                                BigDecimal.valueOf(detalle.getCantidad())
                        )
                        .subtract(
                                detalle.getDescuento() != null
                                        ? detalle.getDescuento()
                                        : BigDecimal.ZERO
                        );

                total = total.add(subtotal);

                respuestas.add(new PedidoDetalleResponse(
                        detalle.getId(),
                        detalle.getIdPlato(),
                        nombrePlato,
                        detalle.getCantidad(),
                        detalle.getPrecioUnit(),
                        subtotal,
                        detalle.getEstadoCocina()
                ));
            }

            resultado.add(new PedidoResponse(
                    pedido.getId(),
                    pedido.getCodigo(),
                    pedido.getIdAtencion(),
                    pedido.getEstado(),
                    pedido.getCreadoEn(),
                    total,
                    respuestas
            ));
        }

        return resultado;
    }
    private String normalizar(String valor) {
        return valor == null
                ? ""
                : valor.trim().toLowerCase(Locale.ROOT);
    }
}