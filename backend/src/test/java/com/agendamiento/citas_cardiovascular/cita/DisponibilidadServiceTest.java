package com.agendamiento.citas_cardiovascular.cita;

import static com.agendamiento.citas_cardiovascular.Datos.LUNES;
import static com.agendamiento.citas_cardiovascular.Datos.MARTES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.cita.dto.CupoResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.CupoResponse.Estado;
import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.cita.entity.Paciente;
import com.agendamiento.citas_cardiovascular.cita.repository.CitaRepository;
import com.agendamiento.citas_cardiovascular.cita.service.DisponibilidadService;
import com.agendamiento.citas_cardiovascular.horario.service.HorarioService;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DisponibilidadServiceTest {

    @Mock
    private CitaRepository repositorio;
    @Mock
    private MedicoService medicoService;
    @Mock
    private HorarioService horarioService;

    private final Medico cardiologa = Datos.cardiologa();

    @Test
    void divideElTurnoEnCuposCompletos() {
        List<CupoResponse> cupos = consultar(LUNES.atTime(8, 0), List.of());

        assertThat(cupos).hasSize(8).allMatch(cupo -> cupo.estado() == Estado.DISPONIBLE);
        assertThat(cupos.getFirst().inicio()).isEqualTo(MARTES.atTime(14, 0));
        assertThat(cupos.getLast().fin()).isEqualTo(MARTES.atTime(18, 0));
    }

    @Test
    void unaCitaDesfasadaOcupaTodosLosCuposQueToca() {
        List<CupoResponse> cupos = consultar(LUNES.atTime(8, 0), List.of(cita(MARTES.atTime(14, 45))));

        assertThat(cupos).extracting(CupoResponse::estado).startsWith(
                Estado.DISPONIBLE, Estado.OCUPADO, Estado.OCUPADO, Estado.DISPONIBLE);
    }

    @Test
    void marcaLosCuposSinDosHorasDeAnticipacion() {
        List<CupoResponse> cupos = consultar(MARTES.atTime(13, 0), List.of(cita(MARTES.atTime(14, 0))));

        assertThat(cupos).extracting(CupoResponse::estado).startsWith(
                Estado.OCUPADO, Estado.SIN_ANTICIPACION, Estado.DISPONIBLE);
    }

    @Test
    void sinTurnoNoHayCupos() {
        when(medicoService.obtener(4L)).thenReturn(cardiologa);
        when(horarioService.buscar(4L, LUNES)).thenReturn(Optional.empty());

        assertThat(servicioEn(LUNES.atTime(8, 0)).consultar(4L, LUNES)).isEmpty();
    }

    private List<CupoResponse> consultar(LocalDateTime ahora, List<Cita> citas) {
        when(medicoService.obtener(4L)).thenReturn(cardiologa);
        when(horarioService.buscar(4L, MARTES))
                .thenReturn(Optional.of(Datos.turno(cardiologa, DayOfWeek.TUESDAY, 14, 18)));
        when(repositorio.buscarCruces(eq(4L), any(), any(), eq(EstadoCita.CANCELADA))).thenReturn(citas);
        return servicioEn(ahora).consultar(4L, MARTES);
    }

    private DisponibilidadService servicioEn(LocalDateTime ahora) {
        return new DisponibilidadService(repositorio, medicoService, horarioService, Datos.relojEn(ahora));
    }

    private static Cita cita(LocalDateTime inicio) {
        return new Cita("ABCDEFGHJK", 4L, inicio, inicio.plusMinutes(30),
                new Paciente("10200300", "Paciente De Prueba", "3000000000"), inicio.minusDays(1));
    }
}
