package com.agendamiento.citas_cardiovascular.compartido.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Rechazo esperado: lleva un código estable para el programa y un mensaje para la persona. */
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
