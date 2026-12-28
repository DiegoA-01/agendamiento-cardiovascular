package com.agendamiento.citas_cardiovascular.medico.dto;

import com.agendamiento.citas_cardiovascular.medico.entity.Medico;

/** Datos públicos de un médico. */
public record MedicoResponse(Long id, String nombre, String especialidad, long duracionMinutos) {

    public static MedicoResponse de(Medico medico) {
        return new MedicoResponse(
                medico.getId(),
                medico.getNombre(),
                medico.getEspecialidad().getNombre(),
                medico.getEspecialidad().getDuracionCita().toMinutes());
    }
}
