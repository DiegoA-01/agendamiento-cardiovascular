package com.agendamiento.citas_cardiovascular.cita;

import static org.assertj.core.api.Assertions.assertThat;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.cita.dto.PacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.entity.Genero;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Cada valor inválido debe dar un único mensaje. */
class PacienteRequestTest {

    private final Validator validador = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void aceptaUnPacienteCompleto() {
        assertThat(validador.validate(Datos.pacienteEscrito())).isEmpty();
    }

    @Test
    void sinDatosSenalaLosOchoCampos() {
        assertThat(validador.validate(new PacienteRequest(null, null, null, null, null, null, null, null))).hasSize(8);
    }

    @ParameterizedTest
    @CsvSource({
        "documento, 10200300, true", "documento, AB123456, true",
        "documento, '', false", "documento, ......, false", "documento, 1234, false",
        "documento, 1234567890123456, false", "documento, 10200300;, false",
        "nombres, María José, true", "nombres, Ñ. D'Arc-Peña, true",
        "nombres, '', false", "nombres, '   ', false", "nombres, A, false", "nombres, Ana 123, false",
        "telefono, 3000000000, true", "telefono, 300 000 0000, true", "telefono, 300-000-0000, true",
        "telefono, +57 300 000 0000, true", "telefono, 573000000000, true", "telefono, 601 000 0000, true",
        "telefono, '', false", "telefono, 300000000, false", "telefono, 30000000000, false",
        "telefono, 1234567890, false", "telefono, 6010000, false", "telefono, 300abc0000, false",
        "correo, a.b@citas.com.co, true",
        "correo, '', false", "correo, sin-arroba, false", "correo, a@b, false", "correo, a@b..co, false",
        "correo, a b@citas.co, false",
        "edad, 0, true", "edad, 120, true", "edad, -1, false", "edad, 121, false",
        "eps, Sura, true", "eps, '', false",
    })
    void validaCadaCampo(String campo, String valor, boolean valido) {
        assertThat(validador.validate(con(campo, valor))).hasSize(valido ? 0 : 1);
    }

    private static PacienteRequest con(String campo, String valor) {
        PacienteRequest base = Datos.pacienteEscrito();
        return new PacienteRequest(
                campo.equals("documento") ? valor : base.documento(),
                campo.equals("nombres") ? valor : base.nombres(),
                base.apellidos(),
                campo.equals("telefono") ? valor : base.telefono(),
                campo.equals("correo") ? valor : base.correo(),
                campo.equals("edad") ? Integer.valueOf(valor) : base.edad(),
                Genero.FEMENINO,
                campo.equals("eps") ? valor : base.eps());
    }
}
