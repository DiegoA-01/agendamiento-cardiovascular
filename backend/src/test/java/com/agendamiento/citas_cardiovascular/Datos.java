package com.agendamiento.citas_cardiovascular;

import com.agendamiento.citas_cardiovascular.cita.dto.PacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.entity.Genero;
import com.agendamiento.citas_cardiovascular.cita.entity.Paciente;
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

    /** Como lo escribe una persona, con espacios y separadores. */
    public static PacienteRequest pacienteEscrito() {
        return new PacienteRequest("10.200.300", "  Paciente   Uno ", "De Prueba", "+57 300 000-0000",
                " Paciente@Citas.test ", 34, Genero.FEMENINO, " EPS  De Prueba");
    }

    public static Paciente paciente() {
        return new Paciente("10200300", "Paciente Uno", "De Prueba", "3000000000",
                "paciente@citas.test", 34, Genero.FEMENINO, "EPS De Prueba");
    }

    public static Horario turno(Medico medico, DayOfWeek dia, int desde, int hasta) {
        return new Horario(1L, medico.getId(), dia, LocalTime.of(desde, 0), LocalTime.of(hasta, 0));
    }
}
