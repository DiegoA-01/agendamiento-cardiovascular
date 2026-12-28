package com.agendamiento.citas_cardiovascular.cita;

import static com.agendamiento.citas_cardiovascular.Datos.LUNES;
import static com.agendamiento.citas_cardiovascular.Datos.MARTES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.cita.dto.CitaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.IdentificarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.PacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.ProgramarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.cita.entity.Paciente;
import com.agendamiento.citas_cardiovascular.cita.repository.CitaRepository;
import com.agendamiento.citas_cardiovascular.cita.service.CitaService;
import com.agendamiento.citas_cardiovascular.cita.service.GeneradorCodigo;
import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import com.agendamiento.citas_cardiovascular.horario.service.HorarioService;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    private static final PacienteRequest PACIENTE =
            new PacienteRequest("10.200.300", "  Paciente   De Prueba ", "300 000-0000");

    @Mock
    private CitaRepository repositorio;
    @Mock
    private MedicoService medicoService;
    @Mock
    private HorarioService horarioService;
    @Mock
    private GeneradorCodigo generadorCodigo;

    private final Medico general = Datos.general();
    private final Medico cardiologa = Datos.cardiologa();
    private CitaService servicio;

    @BeforeEach
    void preparar() {
        servicio = servicioEn(LUNES.atTime(6, 0));
        lenient().when(medicoService.obtener(1L)).thenReturn(general);
        lenient().when(medicoService.obtener(4L)).thenReturn(cardiologa);
        lenient().when(horarioService.buscar(1L, LUNES))
                .thenReturn(Optional.of(Datos.turno(general, DayOfWeek.MONDAY, 7, 13)));
        lenient().when(horarioService.buscar(4L, MARTES))
                .thenReturn(Optional.of(Datos.turno(cardiologa, DayOfWeek.TUESDAY, 14, 18)));
        lenient().when(generadorCodigo.nuevo()).thenReturn("ABCDEFGHJK");
        lenient().when(repositorio.saveAndFlush(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    @Test
    void laDuracionLaPoneLaEspecialidad() {
        assertThat(programar(1L, LUNES.atTime(9, 0)).fin()).isEqualTo(LUNES.atTime(9, 20));
        assertThat(programar(4L, MARTES.atTime(15, 0)).fin()).isEqualTo(MARTES.atTime(15, 30));
    }

    @Test
    void guardaLosDatosDelPacienteNormalizados() {
        programar(1L, LUNES.atTime(9, 0));

        ArgumentCaptor<Cita> guardada = ArgumentCaptor.forClass(Cita.class);
        verify(repositorio).saveAndFlush(guardada.capture());
        assertThat(guardada.getValue().getPaciente())
                .isEqualTo(new Paciente("10200300", "Paciente De Prueba", "3000000000"));
        assertThat(guardada.getValue().getEstado()).isEqualTo(EstadoCita.PROGRAMADA);
    }

    @Test
    void aceptaExactamenteDosHorasDeAnticipacion() {
        assertThat(programar(1L, LUNES.atTime(8, 0)).inicio()).isEqualTo(LUNES.atTime(8, 0));
    }

    @Test
    void rechazaUnSegundoMenosDeDosHoras() {
        servicio = servicioEn(LUNES.atTime(6, 0, 1));
        assertRechazo(1L, LUNES.atTime(8, 0), "ANTICIPACION_INSUFICIENTE");
    }

    @Test
    void rechazaUnaHoraPasada() {
        assertRechazo(1L, LUNES.minusDays(3).atTime(9, 0), "FECHA_PASADA");
    }

    @Test
    void aceptaTerminarJustoAlCierreDelTurno() {
        assertThat(programar(4L, MARTES.atTime(17, 30)).fin()).isEqualTo(MARTES.atTime(18, 0));
    }

    @ParameterizedTest
    @CsvSource({"17:50", "17:31", "13:59", "18:00"})
    void rechazaLoQueNoCabeCompletoEnElTurno(String hora) {
        assertRechazo(4L, LocalDateTime.parse(MARTES + "T" + hora), "FUERA_DE_HORARIO");
    }

    @Test
    void rechazaUnDiaEnQueElMedicoNoAtiende() {
        LocalDate miercoles = MARTES.plusDays(1);
        when(horarioService.buscar(4L, miercoles)).thenReturn(Optional.empty());
        assertRechazo(4L, miercoles.atTime(15, 0), "MEDICO_NO_ATIENDE");
    }

    @Test
    void rechazaUnCruceIgnorandoLasCanceladas() {
        when(repositorio.buscarCruces(1L, LUNES.atTime(9, 0), LUNES.atTime(9, 20), EstadoCita.CANCELADA))
                .thenReturn(List.of(cita(LUNES.atTime(9, 10))));
        assertRechazo(1L, LUNES.atTime(9, 0), "HORA_OCUPADA");
    }

    @Test
    void siOtraReservaGanaLaCarreraInformaHoraOcupada() {
        when(repositorio.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException(
                "x", new RuntimeException("violates exclusion constraint \"cita_sin_cruce\"")));
        assertCodigo(() -> programar(1L, LUNES.atTime(9, 0)), "HORA_OCUPADA");
    }

    @Test
    void unBloqueoMutuoTambienInformaHoraOcupada() {
        when(repositorio.saveAndFlush(any())).thenThrow(new CannotAcquireLockException("deadlock"));
        assertCodigo(() -> programar(1L, LUNES.atTime(9, 0)), "HORA_OCUPADA");
    }

    @Test
    void otroErrorDeIntegridadNoSeDisfraza() {
        when(repositorio.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("otra restricción"));
        assertThatThrownBy(() -> programar(1L, LUNES.atTime(9, 0)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void elInvitadoCancelaConDocumentoYCodigoEscritosDeCualquierForma() {
        Cita cita = cita(LUNES.atTime(9, 0));
        when(repositorio.findByCodigoAndPacienteDocumento("ABCDEFGHJK", "10200300")).thenReturn(Optional.of(cita));

        CitaResponse respuesta =
                servicio.cancelarComoInvitado(new IdentificarCitaRequest("10.200.300", "abcde-fghjk"));

        assertThat(respuesta.estado()).isEqualTo(EstadoCita.CANCELADA);
        assertThat(cita.getCanceladaEn()).isEqualTo(LUNES.atTime(6, 0));
    }

    @Test
    void consultarConDatosEquivocadosNoRevelaCualFallo() {
        when(repositorio.findByCodigoAndPacienteDocumento(any(), any())).thenReturn(Optional.empty());
        assertCodigo(() -> servicio.consultar(new IdentificarCitaRequest("1", "2")), "CITA_NO_ENCONTRADA");
    }

    @Test
    void noSeCancelaDosVeces() {
        Cita cita = cita(LUNES.atTime(9, 0));
        when(repositorio.findByIdAndMedicoId(7L, 1L)).thenReturn(Optional.of(cita));
        servicio.cancelarComoMedico(1L, 7L);
        assertCodigo(() -> servicio.cancelarComoMedico(1L, 7L), "CITA_YA_CANCELADA");
    }

    @Test
    void noSeCancelaUnaCitaQueYaEmpezo() {
        when(repositorio.findByIdAndMedicoId(7L, 1L)).thenReturn(Optional.of(cita(LUNES.atTime(6, 0))));
        assertCodigo(() -> servicio.cancelarComoMedico(1L, 7L), "CITA_YA_INICIADA");
    }

    @Test
    void elMedicoNoCancelaCitasAjenas() {
        when(repositorio.findByIdAndMedicoId(7L, 4L)).thenReturn(Optional.empty());
        assertCodigo(() -> servicio.cancelarComoMedico(4L, 7L), "CITA_NO_ENCONTRADA");
    }

    @Test
    void laAgendaIncluyeElUltimoDiaCompleto() {
        servicio.agenda(1L, LUNES, MARTES);
        verify(repositorio).findByMedicoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
                1L, LUNES.atStartOfDay(), MARTES.plusDays(1).atStartOfDay());
    }

    @ParameterizedTest
    @CsvSource({"-1", "31"})
    void laAgendaLimitaElRango(int dias) {
        assertCodigo(() -> servicio.agenda(1L, LUNES, LUNES.plusDays(dias)), "RANGO_INVALIDO");
    }

    private CitaService servicioEn(LocalDateTime ahora) {
        return new CitaService(repositorio, medicoService, horarioService, generadorCodigo, Datos.relojEn(ahora));
    }

    private CitaResponse programar(Long medicoId, LocalDateTime inicio) {
        return servicio.programar(new ProgramarCitaRequest(medicoId, inicio, PACIENTE));
    }

    private static Cita cita(LocalDateTime inicio) {
        return new Cita("ABCDEFGHJK", 1L, inicio, inicio.plusMinutes(20),
                new Paciente("10200300", "Paciente De Prueba", "3000000000"), inicio.minusDays(1));
    }

    private void assertRechazo(Long medicoId, LocalDateTime inicio, String codigo) {
        assertCodigo(() -> programar(medicoId, inicio), codigo);
        verify(repositorio, never()).saveAndFlush(any());
    }

    private static void assertCodigo(org.assertj.core.api.ThrowableAssert.ThrowingCallable accion, String codigo) {
        assertThatExceptionOfType(ReglaNegocioException.class).isThrownBy(accion)
                .satisfies(e -> assertThat(e.getCodigo()).isEqualTo(codigo))
                .satisfies(e -> assertThat(e.getMessage()).isNotBlank());
    }
}
