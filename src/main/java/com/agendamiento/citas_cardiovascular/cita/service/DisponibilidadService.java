package com.agendamiento.citas_cardiovascular.cita.service;

import com.agendamiento.citas_cardiovascular.cita.dto.CupoResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.CupoResponse.Estado;
import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.cita.repository.CitaRepository;
import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import com.agendamiento.citas_cardiovascular.horario.service.HorarioService;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Divide el turno del médico en cupos del tamaño de su especialidad. */
@Service
@RequiredArgsConstructor
public class DisponibilidadService {

    private final CitaRepository repositorio;
    private final MedicoService medicoService;
    private final HorarioService horarioService;
    private final Clock reloj;

    /** Vacía si el médico no atiende ese día. */
    @Transactional(readOnly = true)
    public List<CupoResponse> consultar(Long medicoId, LocalDate fecha) {
        Medico medico = medicoService.obtener(medicoId);
        return horarioService.buscar(medicoId, fecha)
                .map(horario -> cupos(medico, horario, fecha))
                .orElse(List.of());
    }

    private List<CupoResponse> cupos(Medico medico, Horario horario, LocalDate fecha) {
        Duration duracion = medico.getEspecialidad().getDuracionCita();
        LocalDateTime apertura = fecha.atTime(horario.getHoraInicio());
        LocalDateTime cierre = fecha.atTime(horario.getHoraFin());
        LocalDateTime primeraHora = LocalDateTime.now(reloj).plus(CitaService.ANTICIPACION_MINIMA);
        List<Cita> citas = repositorio.buscarCruces(medico.getId(), apertura, cierre, EstadoCita.CANCELADA);

        return Stream.iterate(apertura, inicio -> !inicio.plus(duracion).isAfter(cierre), inicio -> inicio.plus(duracion))
                .map(inicio -> {
                    LocalDateTime fin = inicio.plus(duracion);
                    return new CupoResponse(inicio, fin, estado(inicio, fin, citas, primeraHora));
                })
                .toList();
    }

    private static Estado estado(
            LocalDateTime inicio, LocalDateTime fin, List<Cita> citas, LocalDateTime primeraHora) {
        if (citas.stream().anyMatch(cita -> cita.seCruzaCon(inicio, fin))) {
            return Estado.OCUPADO;
        }
        return inicio.isBefore(primeraHora) ? Estado.SIN_ANTICIPACION : Estado.DISPONIBLE;
    }
}
