package com.agendamiento.citas_cardiovascular;

import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import com.agendamiento.citas_cardiovascular.medico.entity.Especialidad;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Datos inventados para las pruebas. */
public final class Datos {

    public static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    public static final LocalDate LUNES = LocalDate.of(2026, 3, 30);
    public static final LocalDate MARTES = LUNES.plusDays(1);

    private Datos() {
    }

    public static Clock relojEn(LocalDateTime ahora) {
        return Clock.fixed(ahora.atZone(BOGOTA).toInstant(), BOGOTA);
    }

    public static Medico general() {
        return new Medico(1L, "Médico General", Especialidad.MEDICINA_GENERAL, "general@citas.test", null);
    }

    public static Medico cardiologa() {
        return new Medico(4L, "Médica Cardióloga", Especialidad.CARDIOLOGIA, "cardio@citas.test", null);
    }

    public static Horario turno(Medico medico, DayOfWeek dia, int desde, int hasta) {
        return new Horario(1L, medico.getId(), dia, LocalTime.of(desde, 0), LocalTime.of(hasta, 0));
    }
}
