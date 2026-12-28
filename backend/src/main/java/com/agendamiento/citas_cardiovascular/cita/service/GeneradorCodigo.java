package com.agendamiento.citas_cardiovascular.cita.service;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Crea el código que recibe el paciente al agendar.
 *
 * <p>Funciona como una contraseña de la cita, por eso usa {@link SecureRandom} y no números seguidos, que se
 * podrían adivinar. Omite los caracteres que se confunden al dictarlos (0/O, 1/I/L).
 */
@Component
public class GeneradorCodigo {

    static final String ALFABETO = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    static final int LARGO = 10;

    private final SecureRandom azar = new SecureRandom();

    public String nuevo() {
        return azar.ints(LARGO, 0, ALFABETO.length())
                .mapToObj(i -> String.valueOf(ALFABETO.charAt(i)))
                .collect(Collectors.joining());
    }
}
