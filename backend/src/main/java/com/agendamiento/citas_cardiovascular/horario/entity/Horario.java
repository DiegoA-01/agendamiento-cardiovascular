package com.agendamiento.citas_cardiovascular.horario.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Turno de un médico en un día de la semana. Corresponde a la tabla {@code horario}. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long medicoId;

    @Enumerated(EnumType.STRING)
    private DayOfWeek dia;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    /** El rato completo cabe en el turno. Terminar a la hora de cierre es válido (RN-05). */
    public boolean contiene(LocalDateTime inicio, LocalDateTime fin) {
        LocalDate fecha = inicio.toLocalDate();
        return fecha.getDayOfWeek() == dia
                && !inicio.isBefore(fecha.atTime(horaInicio))
                && !fin.isAfter(fecha.atTime(horaFin));
    }
}
