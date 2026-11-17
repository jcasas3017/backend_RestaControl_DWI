package com.utp.restacontrol.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utp.restacontrol.dto.ControlMesaResponse;
import com.utp.restacontrol.model.Atencion;
import com.utp.restacontrol.model.Mesa;
import com.utp.restacontrol.model.Reserva;
import com.utp.restacontrol.repository.AtencionRepository;
import com.utp.restacontrol.repository.MesaRepository;
import com.utp.restacontrol.repository.ReservaRepository;

@Service
public class ControlMesaService {

    private static final int DURACION_RESERVA_MINUTOS = 120;

    private final MesaRepository mesaRepository;
    private final AtencionRepository atencionRepository;
    private final ReservaRepository reservaRepository;

    public ControlMesaService(
            MesaRepository mesaRepository,
            AtencionRepository atencionRepository,
            ReservaRepository reservaRepository
    ) {
        this.mesaRepository = mesaRepository;
        this.atencionRepository = atencionRepository;
        this.reservaRepository = reservaRepository;
    }

    @Transactional(readOnly = true)
    public List<ControlMesaResponse> consultar(LocalDateTime fechaHora) {

        List<Mesa> mesas = mesaRepository.findAll();

        // Consultar únicamente las atenciones que siguen abiertas.
        // Una atención pagada y cerrada ya no ocupa la mesa.
        Map<UUID, Atencion> atenciones = atencionRepository
                .buscarAtencionesAbiertas()
                .stream()
                .filter(a -> a.getIdMesa() != null)
                .collect(Collectors.toMap(
                        Atencion::getIdMesa,
                        Function.identity(),
                        (primera, segunda) -> primera
                ));

        LocalDateTime inicioVentana =
                fechaHora.minusMinutes(DURACION_RESERVA_MINUTOS);

        Map<UUID, Reserva> reservas = reservaRepository
                .buscarReservasEnFechaHora(fechaHora, inicioVentana)
                .stream()
                .collect(Collectors.toMap(
                        Reserva::getIdMesa,
                        Function.identity(),
                        (primera, segunda) -> primera
                ));

        return mesas.stream()
                .sorted(Comparator.comparing(
                        Mesa::getCodigo,
                        Comparator.nullsLast(
                                String.CASE_INSENSITIVE_ORDER
                        )
                ))
                .map(mesa -> {
                    Atencion atencion = atenciones.get(mesa.getId());
                    Reserva reserva = reservas.get(mesa.getId());

                    String estadoVisual;

                    if (!Boolean.TRUE.equals(mesa.getActiva())
                            || normalizar(mesa.getEstado())
                                    .equals("mantenimiento")) {

                        estadoVisual = "NO_DISPONIBLE";

                    } else if (atencion != null) {

                        estadoVisual = "OCUPADA";

                    } else if (reserva != null) {

                        estadoVisual = "RESERVADA";

                    } else {

                        estadoVisual = "DISPONIBLE";
                    }

                    return new ControlMesaResponse(
                            mesa.getId(),
                            mesa.getCodigo(),
                            mesa.getCapacidad(),
                            mesa.getUbicacion(),
                            mesa.getActiva(),
                            mesa.getEstado(),
                            estadoVisual,
                            atencion != null ? atencion.getId() : null,
                            reserva != null ? reserva.getId() : null
                    );
                })
                .toList();
    }

    private String normalizar(String valor) {
        return valor == null
                ? ""
                : valor.trim().toLowerCase(Locale.ROOT);
    }
}
