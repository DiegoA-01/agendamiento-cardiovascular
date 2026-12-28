package com.agendamiento.citas_cardiovascular.cita.dto;

import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import java.time.LocalDateTime;

/** Lo que ve el invitado de su propia cita. */
public record CitaResponse(
        String codigo,
        String medico,
        String especialidad,
        LocalDateTime inicio,
        LocalDateTime fin,
        EstadoCita estado,
        String paciente) {

    public static CitaResponse de(Cita cita, Medico medico) {
        return new CitaResponse(
                cita.getCodigo(),
                medico.getNombre(),
                medico.getEspecialidad().getNombre(),
                cita.getInicio(),
                cita.getFin(),
                cita.getEstado(),
                (cita.getPaciente().nombres() + " " + cita.getPaciente().apellidos()).strip());
    }
}
