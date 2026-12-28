package com.agendamiento.citas_cardiovascular.medico.entity;

import java.time.Duration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** La especialidad fija la duración de la cita (RN-04). */
@Getter
@RequiredArgsConstructor
public enum Especialidad {
    MEDICINA_GENERAL("Medicina general", Duration.ofMinutes(20)),
    CARDIOLOGIA("Cardiología", Duration.ofMinutes(30));

    private final String nombre;
    private final Duration duracionCita;
}
