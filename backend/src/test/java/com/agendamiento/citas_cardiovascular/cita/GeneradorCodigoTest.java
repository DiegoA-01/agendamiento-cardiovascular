package com.agendamiento.citas_cardiovascular.cita;

import static org.assertj.core.api.Assertions.assertThat;

import com.agendamiento.citas_cardiovascular.cita.service.GeneradorCodigo;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class GeneradorCodigoTest {

    @Test
    void generaCodigosDistintosSinCaracteresConfusos() {
        GeneradorCodigo generador = new GeneradorCodigo();
        assertThat(Stream.generate(generador::nuevo).limit(1000).toList())
                .doesNotHaveDuplicates()
                .allMatch(codigo -> codigo.matches("[2-9A-HJKMNP-Z]{10}"));
    }
}
