package com.agendamiento.citas_cardiovascular.horario;

import static org.assertj.core.api.Assertions.assertThat;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HorarioTest {

    private final Horario turno = Datos.turno(Datos.cardiologa(), DayOfWeek.TUESDAY, 14, 18);

    @ParameterizedTest
    @CsvSource({
        "2026-03-31T14:00, 2026-03-31T14:30, true",
        "2026-03-31T17:30, 2026-03-31T18:00, true",
        "2026-03-31T17:31, 2026-03-31T18:01, false",
        "2026-03-31T13:59, 2026-03-31T14:29, false",
        "2026-03-31T17:50, 2026-04-01T00:20, false",
        "2026-04-01T15:00, 2026-04-01T15:30, false",
    })
    void contieneSoloLoQueCabeCompleto(LocalDateTime inicio, LocalDateTime fin, boolean esperado) {
        assertThat(turno.contiene(inicio, fin)).isEqualTo(esperado);
    }
}
