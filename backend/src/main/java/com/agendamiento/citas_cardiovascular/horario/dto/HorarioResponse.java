package com.agendamiento.citas_cardiovascular.horario.dto;

import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import java.time.LocalTime;

/** El día va de 1 (lunes) a 7 (domingo). */
public record HorarioResponse(int dia, LocalTime horaInicio, LocalTime horaFin) {

    public static HorarioResponse de(Horario horario) {
        return new HorarioResponse(horario.getDia().getValue(), horario.getHoraInicio(), horario.getHoraFin());
    }
}
