package com.agendamiento.citas_cardiovascular.cita;

import static org.assertj.core.api.Assertions.assertThat;

import com.agendamiento.citas_cardiovascular.cita.dto.PacienteRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PacienteRequestTest {

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @ValueSource(strings = {"10200300", "10.200.300", "AB123456"})
    void aceptaDocumentosHabituales(String documento) {
        assertThat(errores(documento, "3000000000")).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"......", "1234", "1234567890123456", "10200300;"})
    void rechazaDocumentosInvalidos(String documento) {
        assertThat(errores(documento, "3000000000")).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"300 000 0000", "300-000-0000", "+57 300 000 0000", "6010000"})
    void aceptaTelefonosHabituales(String telefono) {
        assertThat(errores("10200300", telefono)).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "no tiene", "30000000000000"})
    void rechazaTelefonosInvalidos(String telefono) {
        assertThat(errores("10200300", telefono)).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "     ", "Ana", "Ana "})
    void unNombreInvalidoTieneUnSoloMensaje(String nombre) {
        assertThat(validador.validate(new PacienteRequest("10200300", nombre, "3000000000"))).hasSize(1);
    }

    private int errores(String documento, String telefono) {
        return validador.validate(new PacienteRequest(documento, "Paciente De Prueba", telefono)).size();
    }
}
