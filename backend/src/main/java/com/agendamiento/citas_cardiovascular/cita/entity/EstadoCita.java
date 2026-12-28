package com.agendamiento.citas_cardiovascular.cita.entity;

/** Estado de una cita. Solo {@link #PROGRAMADA} ocupa la hora (RN-03). */
public enum EstadoCita {
    PROGRAMADA,
    CANCELADA,
    /** El paciente no se presentó. */
    NO_ASISTIO,
    /** El paciente llegó tarde y ya no se pudo atender. */
    LLEGO_TARDE
}
