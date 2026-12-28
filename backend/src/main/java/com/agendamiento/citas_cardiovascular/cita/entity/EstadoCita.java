package com.agendamiento.citas_cardiovascular.cita.entity;

/** Estado de una cita. Todos ocupan la hora, excepto {@link #CANCELADA} (RN-03). */
public enum EstadoCita {
    PROGRAMADA,
    CANCELADA,
    /** El paciente no se presentó. */
    NO_ASISTIO,
    /** El paciente llegó tarde y ya no se pudo atender. */
    LLEGO_TARDE
}
