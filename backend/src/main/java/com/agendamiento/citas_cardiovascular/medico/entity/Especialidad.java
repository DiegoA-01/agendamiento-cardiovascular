package com.agendamiento.citas_cardiovascular.medico.entity;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Especialidades y cuánto dura la cita de cada una (RN-04).
 *
 * <p>La duración vive solo aquí. Cambiarla en este punto la cambia en todo el sistema para las citas nuevas.
 */
@Getter
@RequiredArgsConstructor
public enum Especialidad {
    MEDICINA_GENERAL("Medicina general", Duration.ofMinutes(20)),
    CARDIOLOGIA("Cardiología", Duration.ofMinutes(30));

    private final String nombre;
    private final Duration duracionCita;
}
