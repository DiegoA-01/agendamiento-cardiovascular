package com.agendamiento.citas_cardiovascular.compartido.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj único del sistema, en hora de Bogotá (RN-08).
 *
 * <p>Toda la aplicación pide la hora a este {@link Clock} y nunca directamente al sistema. Así la hora es la
 * misma en cualquier servidor y las pruebas pueden fijarla.
 */
@Configuration
public class RelojConfig {

    public static final ZoneId ZONA = ZoneId.of("America/Bogota");

    @Bean
    Clock reloj() {
        return Clock.system(ZONA);
    }
}
