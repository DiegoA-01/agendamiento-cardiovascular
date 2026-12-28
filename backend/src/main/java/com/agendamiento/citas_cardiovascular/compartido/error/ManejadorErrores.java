package com.agendamiento.citas_cardiovascular.compartido.error;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Convierte las excepciones en respuestas de error con un mismo formato (RFC 9457).
 *
 * <p>Cada respuesta trae {@code codigo} y {@code detail}. Si fallan los datos del formulario, también trae
 * {@code errores}, con un mensaje por campo.
 */
@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ReglaNegocioException.class)
    ProblemDetail reglaNegocio(ReglaNegocioException e) {
        return problema(e.getEstado(), e.getCodigo(), e.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders cabeceras, HttpStatusCode estado, WebRequest solicitud) {
        Map<String, String> errores = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail problema =
                problema(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Revise los datos marcados.");
        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e, HttpHeaders cabeceras, HttpStatusCode estado, WebRequest solicitud) {
        return ResponseEntity.badRequest().body(problema(
                HttpStatus.BAD_REQUEST, "SOLICITUD_ILEGIBLE", "La solicitud no tiene el formato esperado."));
    }

    private static ProblemDetail problema(HttpStatus estado, String codigo, String mensaje) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, mensaje);
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
