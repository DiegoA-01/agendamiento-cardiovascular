package com.agendamiento.citas_cardiovascular.integracion;

import com.agendamiento.citas_cardiovascular.Datos;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

class RelojAjustable extends Clock {

    private volatile Instant ahora;

    void ponerEn(LocalDateTime fecha) {
        ahora = fecha.atZone(Datos.BOGOTA).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return Datos.BOGOTA;
    }

    @Override
    public Clock withZone(ZoneId zona) {
        return Clock.fixed(ahora, zona);
    }

    @Override
    public Instant instant() {
        return ahora;
    }
}
