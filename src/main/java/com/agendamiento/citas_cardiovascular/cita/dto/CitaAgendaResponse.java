package com.agendamiento.citas_cardiovascular.cita.dto;

import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import java.time.LocalDateTime;

/** Lo que ve el médico de una cita de su agenda. El código no se incluye: es la llave del paciente. */
public record CitaAgendaResponse(
        Long id,
        LocalDateTime inicio,
        LocalDateTime fin,
        EstadoCita estado,
        String documento,
        String nombre,
        String telefono) {

    public static CitaAgendaResponse de(Cita cita) {
        return new CitaAgendaResponse(
                cita.getId(),
                cita.getInicio(),
                cita.getFin(),
                cita.getEstado(),
                cita.getPaciente().documento(),
                cita.getPaciente().nombre(),
                cita.getPaciente().telefono());
    }
}
