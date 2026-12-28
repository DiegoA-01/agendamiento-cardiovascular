package com.agendamiento.citas_cardiovascular.compartido.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Rechazo esperado de una regla, no una falla del programa.
 *
 * <p>Lleva un código estable para que lo use la interfaz y un mensaje para mostrar a la persona (RN-06).
 */
@Getter
public class ReglaNegocioException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    public ReglaNegocioException(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }
}
