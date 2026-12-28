package com.agendamiento.citas_cardiovascular.cita.dto;

import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import java.time.LocalDateTime;

/**
 * Lo que ve el invitado de una cita.
 *
 * <p>No incluye nombre, correo ni motivo: para reconocer su cita no los necesita.
 */
public record CitaResponse(
        Long id,
        String medico,
        String especialidad,
        LocalDateTime inicio,
        LocalDateTime fin,
        EstadoCita estado) {

    public static CitaResponse de(Cita cita, Medico medico) {
        return new CitaResponse(
                cita.getId(),
                medico.getNombre(),
                medico.getEspecialidad().getNombre(),
                cita.getInicio(),
                cita.getFin(),
                cita.getEstado());
    }
}
