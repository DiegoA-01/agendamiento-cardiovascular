package com.agendamiento.citas_cardiovascular.cita.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Lo que el médico puede informar de una cita que no se atendió. */
@Getter
@RequiredArgsConstructor
public enum Novedad {
    NO_ASISTIO(EstadoCita.NO_ASISTIO),
    LLEGO_TARDE(EstadoCita.LLEGO_TARDE);

    private final EstadoCita estado;
}
