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
import com.agendamiento.citas_cardiovascular.cita.dto.AdelantarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.AtenderPacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.CitaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.IdentificacionRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.ObservacionRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.ProgramarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.cita.entity.Novedad;
import com.agendamiento.citas_cardiovascular.cita.repository.CitaRepository;
import com.agendamiento.citas_cardiovascular.cita.service.CitaService;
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

    @Mock
    private CitaRepository repositorio;
    @Mock
    private MedicoService medicoService;
    @Mock
    private HorarioService horarioService;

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
                .isEqualTo(Datos.paciente());
        assertThat(guardada.getValue().getMotivo()).isEqualTo("Control de prueba");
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
    void rechazaUnCruce() {
        when(repositorio.buscarCruces(1L, LUNES.atTime(9, 0), LUNES.atTime(9, 20)))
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
    void elInvitadoCancelaConSusDatosEscritosDeCualquierForma() {
        Cita cita = cita(LUNES.atTime(9, 0));
        when(repositorio.findByIdAndPacienteDocumentoAndPacienteTelefono(7L, "AB10200", "3000000000")).thenReturn(Optional.of(cita));

        CitaResponse respuesta = servicio.cancelarComoInvitado(7L, new IdentificacionRequest("ab-10.200", "+57 300 000-0000"));

        assertThat(respuesta.estado()).isEqualTo(EstadoCita.CANCELADA);
        assertThat(cita.getCanceladaEn()).isEqualTo(LUNES.atTime(6, 0));
    }

    @Test
    void elInvitadoNoCancelaCitasAjenas() {
        when(repositorio.findByIdAndPacienteDocumentoAndPacienteTelefono(7L, "10200300", "3110000000")).thenReturn(Optional.empty());
        assertCodigo(
                () -> servicio.cancelarComoInvitado(7L, new IdentificacionRequest("10200300", "3110000000")),
                "CITA_NO_ENCONTRADA");
    }

    @Test
    void consultaSoloLasCitasProximasDelPaciente() {
        when(repositorio.findByPacienteDocumentoAndPacienteTelefonoAndEstadoAndInicioAfterOrderByInicio(
                "10200300", "3000000000", EstadoCita.PROGRAMADA, LUNES.atTime(6, 0)))
                .thenReturn(List.of(cita(LUNES.atTime(9, 0))));
        assertThat(servicio.consultar(new IdentificacionRequest("10.200.300", "300 000 0000")))
                .extracting(CitaResponse::inicio).containsExactly(LUNES.atTime(9, 0));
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
    void laNovedadLiberaLaHoraYGuardaLaObservacion() {
        servicio = servicioEn(LUNES.atTime(9, 10));
        Cita cita = enAgenda(LUNES.atTime(9, 0));

        servicio.observar(1L, 7L, new ObservacionRequest(Novedad.LLEGO_TARDE, " Llegó a las 9:15 "));

        assertThat(cita.getEstado()).isEqualTo(EstadoCita.LLEGO_TARDE);
        assertThat(cita.getObservacion()).isEqualTo("Llegó a las 9:15");
    }

    @Test
    void unaObservacionSinNovedadNoCambiaElEstado() {
        Cita cita = enAgenda(LUNES.atTime(9, 0));
        servicio.observar(1L, 7L, new ObservacionRequest(null, "Trae exámenes"));
        assertThat(cita.getEstado()).isEqualTo(EstadoCita.PROGRAMADA);
    }

    @Test
    void noHayNovedadAntesDeLaHora() {
        enAgenda(LUNES.atTime(9, 0));
        assertCodigo(() -> servicio.observar(1L, 7L, new ObservacionRequest(Novedad.NO_ASISTIO, "No llegó")),
                "CITA_NO_INICIADA");
    }

    @Test
    void noHayNovedadDeUnaCitaCancelada() {
        enAgenda(LUNES.atTime(9, 0)).cancelar(LUNES.atTime(6, 0));
        servicio = servicioEn(LUNES.atTime(9, 10));
        assertCodigo(() -> servicio.observar(1L, 7L, new ObservacionRequest(Novedad.NO_ASISTIO, "No llegó")),
                "CITA_NO_PROGRAMADA");
    }

    @Test
    void adelantaAUnaHoraQueYaEmpezoPeroNoHaTerminado() {
        servicio = servicioEn(LUNES.atTime(9, 10));
        enAgenda(LUNES.atTime(9, 20));

        Cita cita = servicio.adelantar(1L, 7L, new AdelantarCitaRequest(LUNES.atTime(9, 0)));

        assertThat(cita.getInicio()).isEqualTo(LUNES.atTime(9, 0));
        assertThat(cita.getFin()).isEqualTo(LUNES.atTime(9, 20));
    }

    @ParameterizedTest
    @CsvSource({
        "2026-03-30T08:40, HORA_TERMINADA",
        "2026-03-30T06:50, HORA_TERMINADA",
        "2026-03-30T10:00, NO_ES_ADELANTO",
        "2026-03-30T10:20, NO_ES_ADELANTO",
        "2026-03-29T10:00, NO_ES_ADELANTO",
    })
    void rechazaAdelantosQueNoCorresponden(LocalDateTime destino, String codigo) {
        servicio = servicioEn(LUNES.atTime(9, 0));
        enAgenda(LUNES.atTime(10, 0));
        assertCodigo(() -> servicio.adelantar(1L, 7L, new AdelantarCitaRequest(destino)), codigo);
        verify(repositorio, never()).saveAndFlush(any());
    }

    @Test
    void noAdelantaFueraDelTurno() {
        enAgenda(LUNES.atTime(9, 0));
        assertCodigo(() -> servicio.adelantar(1L, 7L, new AdelantarCitaRequest(LUNES.atTime(6, 50))),
                "FUERA_DE_HORARIO");
    }

    @Test
    void noAdelantaUnaCitaQueYaEmpezo() {
        servicio = servicioEn(LUNES.atTime(9, 0));
        enAgenda(LUNES.atTime(9, 0));
        assertCodigo(() -> servicio.adelantar(1L, 7L, new AdelantarCitaRequest(LUNES.atTime(8, 50))),
                "CITA_YA_INICIADA");
    }

    @Test
    void elMedicoAtiendeAOtraPersonaSinAnticipacion() {
        servicio = servicioEn(LUNES.atTime(9, 10));
        assertThat(atender(LUNES.atTime(9, 0)).fin()).isEqualTo(LUNES.atTime(9, 20));
    }

    @Test
    void elMedicoNoUsaUnaHoraTerminadaNiOcupada() {
        servicio = servicioEn(LUNES.atTime(9, 20));
        assertCodigo(() -> atender(LUNES.atTime(9, 0)), "HORA_TERMINADA");
        when(repositorio.buscarCruces(1L, LUNES.atTime(9, 20), LUNES.atTime(9, 40)))
                .thenReturn(List.of(cita(LUNES.atTime(9, 20))));
        assertCodigo(() -> atender(LUNES.atTime(9, 20)), "HORA_OCUPADA");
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
        return new CitaService(repositorio, medicoService, horarioService, Datos.relojEn(ahora));
    }

    private CitaResponse programar(Long medicoId, LocalDateTime inicio) {
        return servicio.programar(new ProgramarCitaRequest(medicoId, inicio, Datos.pacienteEscrito(), " Control de prueba "));
    }

    private CitaResponse atender(LocalDateTime inicio) {
        return servicio.atenderEnHoraLibre(1L, new AtenderPacienteRequest(inicio, Datos.pacienteEscrito(), "Control"));
    }

    private Cita enAgenda(LocalDateTime inicio) {
        Cita cita = cita(inicio);
        when(repositorio.findByIdAndMedicoId(7L, 1L)).thenReturn(Optional.of(cita));
        return cita;
    }

    private static Cita cita(LocalDateTime inicio) {
        return new Cita(1L, inicio, inicio.plusMinutes(20),
                Datos.paciente(), "Control", inicio.minusDays(1));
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
