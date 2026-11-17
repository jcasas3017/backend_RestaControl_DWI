package com.utp.restacontrol.service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utp.restacontrol.dto.AtencionRequest;
import com.utp.restacontrol.dto.AtencionResponse;
import com.utp.restacontrol.model.Atencion;
import com.utp.restacontrol.model.Mesa;
import com.utp.restacontrol.model.Reserva;
import com.utp.restacontrol.repository.AtencionRepository;
import com.utp.restacontrol.repository.ClienteRepository;
import com.utp.restacontrol.repository.MesaRepository;
import com.utp.restacontrol.repository.ReservaRepository;
import com.utp.restacontrol.repository.UsuarioRepository;
import com.utp.restacontrol.model.Usuario;
import com.utp.restacontrol.model.Rol;
import com.utp.restacontrol.dto.AtencionDetalleResponse;

@Service
public class AtencionService {

    private static final int DURACION_RESERVA_MINUTOS = 120;

    private final AtencionRepository atencionRepository;
    private final MesaRepository mesaRepository;
    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public AtencionService(
            AtencionRepository atencionRepository,
            MesaRepository mesaRepository,
            ReservaRepository reservaRepository,
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.atencionRepository = atencionRepository;
        this.mesaRepository = mesaRepository;
        this.reservaRepository = reservaRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public AtencionResponse ocuparMesa(AtencionRequest request) {

        // Bloquea la fila de la mesa durante la transacción.
        Mesa mesa = mesaRepository.buscarPorIdParaOcupar(request.idMesa())
                .orElseThrow(() ->
                        new IllegalArgumentException("La mesa no existe.")
                );

        if (!Boolean.TRUE.equals(mesa.getActiva())
                || normalizar(mesa.getEstado()).equals("mantenimiento")) {
            throw new IllegalArgumentException(
                    "La mesa no está disponible para atención."
            );
        }

        if (!clienteRepository.existsById(request.idCliente())) {
            throw new IllegalArgumentException(
                    "El cliente seleccionado no existe."
            );
        }

        Usuario mozo = usuarioRepository.findById(request.idMozo())
            .orElseThrow(() ->
                    new IllegalArgumentException(
                            "El mozo seleccionado no existe."
                    )
            );

        if (!Boolean.TRUE.equals(mozo.getActivo())) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado está inactivo."
            );
        }

        boolean tieneRolMozo = mozo.getRoles() != null
                && mozo.getRoles().stream()
                        .map(Rol::getNombre)
                        .anyMatch(nombre ->
                                "ROLE_MOZO".equalsIgnoreCase(nombre)
                        );

        if (!tieneRolMozo) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado no tiene el rol de MOZO."
            );
        }

        long atencionesAbiertas =
                atencionRepository.contarAtencionesAbiertas(mesa.getId());

        if (atencionesAbiertas > 0) {
            throw new IllegalArgumentException(
                    "La mesa ya tiene una atención abierta."
            );
        }

        LocalDateTime ahora = LocalDateTime.now();

        long reservasVigentes =
                reservaRepository.contarReservasVigentes(
                        mesa.getId(),
                        ahora,
                        ahora.minusMinutes(DURACION_RESERVA_MINUTOS)
                );

        Reserva reserva = null;

        if (request.idReserva() != null) {
            reserva = reservaRepository.findById(request.idReserva())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "La reserva seleccionada no existe."
                            )
                    );

            if (!mesa.getId().equals(reserva.getIdMesa())) {
                throw new IllegalArgumentException(
                        "La reserva no pertenece a la mesa."
                );
            }

            if (!request.idCliente().equals(reserva.getIdCliente())) {
                throw new IllegalArgumentException(
                        "La reserva pertenece a otro cliente."
                );
            }

            if (!esReservaVigente(reserva, ahora)) {
                throw new IllegalArgumentException(
                        "La reserva no está vigente."
                );
            }

        } else if (reservasVigentes > 0) {
            throw new IllegalArgumentException(
                    "La mesa tiene una reserva vigente."
            );
        }

        if (reserva != null && reservasVigentes > 1) {
            throw new IllegalArgumentException(
                    "Existen reservas superpuestas para esta mesa."
            );
        }

        Atencion atencion = new Atencion();

        atencion.setIdMesa(mesa.getId());
        atencion.setIdCliente(request.idCliente());
        atencion.setIdMozo(request.idMozo());
        atencion.setIdReserva(request.idReserva());

        atencion.setEstado("Abierta");
        atencion.setEstadoPago("Pendiente");
        atencion.setAperturaEn(ahora);

        Atencion guardada = atencionRepository.saveAndFlush(atencion);

        return new AtencionResponse(
                guardada.getId(),
                guardada.getCodigo(),
                guardada.getIdMesa(),
                guardada.getIdCliente(),
                guardada.getIdMozo(),
                guardada.getIdReserva(),
                guardada.getEstado(),
                guardada.getEstadoPago(),
                guardada.getAperturaEn()
        );
    }

    private boolean esReservaVigente(
            Reserva reserva,
            LocalDateTime ahora
    ) {
        if (!normalizar(reserva.getEstado()).equals("pendiente")
                && !normalizar(reserva.getEstado()).equals("confirmada")) {
            return false;
        }

        LocalDateTime inicio = reserva.getFechaHora();
        LocalDateTime fin = inicio.plusMinutes(DURACION_RESERVA_MINUTOS);

        return !ahora.isBefore(inicio) && ahora.isBefore(fin);
    }

    private String normalizar(String valor) {
        return valor == null
                ? ""
                : valor.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public AtencionDetalleResponse obtenerDetalle(UUID id) {

        Atencion atencion = atencionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La atención seleccionada no existe."
                        )
                );

        Mesa mesa = mesaRepository.findById(atencion.getIdMesa())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La mesa asociada no existe."
                        )
                );

        var cliente = clienteRepository.findById(atencion.getIdCliente())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El cliente asociado no existe."
                        )
                );

        Usuario mozo = usuarioRepository.findById(atencion.getIdMozo())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El mozo asociado no existe."
                        )
                );

        String nombreCliente = (
                cliente.getNombres() + " " + cliente.getApellidos()
        ).trim();

        String nombreMozo = (
                mozo.getNombres() + " " + mozo.getApellidos()
        ).trim();

        return new AtencionDetalleResponse(
                atencion.getId(),
                atencion.getCodigo(),
                mesa.getId(),
                mesa.getCodigo(),
                cliente.getId(),
                nombreCliente,
                mozo.getId(),
                nombreMozo,
                atencion.getIdReserva(),
                atencion.getEstado(),
                atencion.getEstadoPago(),
                atencion.getAperturaEn(),
                atencion.getCierreEn()
        );
    }
}
