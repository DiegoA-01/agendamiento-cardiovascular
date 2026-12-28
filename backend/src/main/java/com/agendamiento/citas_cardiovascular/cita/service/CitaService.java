package com.agendamiento.citas_cardiovascular.cita.service;

import com.agendamiento.citas_cardiovascular.cita.dto.CitaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.IdentificarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.PacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.ProgramarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.cita.entity.Paciente;
import com.agendamiento.citas_cardiovascular.cita.repository.CitaRepository;
import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import com.agendamiento.citas_cardiovascular.horario.service.HorarioService;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CitaService {

    /** RN-01. */
    public static final Duration ANTICIPACION_MINIMA = Duration.ofHours(2);

    private static final int MAXIMO_DIAS_AGENDA = 31;
    private static final String RESTRICCION_CRUCE = "cita_sin_cruce";

    private final CitaRepository repositorio;
    private final MedicoService medicoService;
    private final HorarioService horarioService;
    private final GeneradorCodigo generadorCodigo;
    private final Clock reloj;

    @Transactional
    public CitaResponse programar(ProgramarCitaRequest solicitud) {
        Medico medico = medicoService.obtener(solicitud.medicoId());
        LocalDateTime ahora = LocalDateTime.now(reloj);
        LocalDateTime inicio = solicitud.inicio().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime fin = inicio.plus(medico.getEspecialidad().getDuracionCita());

        exigirAnticipacion(inicio, ahora);
        exigirHorario(medico, inicio, fin);
        if (!repositorio.buscarCruces(medico.getId(), inicio, fin, EstadoCita.CANCELADA).isEmpty()) {
            throw horaOcupada();
        }

        Cita cita = new Cita(generadorCodigo.nuevo(), medico.getId(), inicio, fin,
                normalizar(solicitud.paciente()), solicitud.motivo().strip(), ahora);
        return CitaResponse.de(guardar(cita), medico);
    }

    @Transactional(readOnly = true)
    public CitaResponse consultar(IdentificarCitaRequest solicitud) {
        Cita cita = identificar(solicitud);
        return CitaResponse.de(cita, medicoService.obtener(cita.getMedicoId()));
    }

    @Transactional
    public CitaResponse cancelarComoInvitado(IdentificarCitaRequest solicitud) {
        Cita cita = identificar(solicitud);
        cita.cancelar(LocalDateTime.now(reloj));
        return CitaResponse.de(cita, medicoService.obtener(cita.getMedicoId()));
    }

    @Transactional
    public Cita cancelarComoMedico(Long medicoId, Long citaId) {
        Cita cita = repositorio.findByIdAndMedicoId(citaId, medicoId).orElseThrow(() -> new ReglaNegocioException(
                HttpStatus.NOT_FOUND, "CITA_NO_ENCONTRADA", "No encontramos esa cita en su agenda."));
        cita.cancelar(LocalDateTime.now(reloj));
        return cita;
    }

    /** Citas del médico entre dos fechas, ambas incluidas. */
    @Transactional(readOnly = true)
    public List<Cita> agenda(Long medicoId, LocalDate desde, LocalDate hasta) {
        long dias = ChronoUnit.DAYS.between(desde, hasta) + 1;
        if (dias < 1 || dias > MAXIMO_DIAS_AGENDA) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "RANGO_INVALIDO",
                    "Elija un rango de 1 a " + MAXIMO_DIAS_AGENDA + " días.");
        }
        return repositorio.findByMedicoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
                medicoId, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    private void exigirAnticipacion(LocalDateTime inicio, LocalDateTime ahora) {
        if (inicio.isBefore(ahora)) {
            throw rechazo("FECHA_PASADA", "Esa hora ya pasó. Elija una más adelante.");
        }
        if (inicio.isBefore(ahora.plus(ANTICIPACION_MINIMA))) {
            throw rechazo("ANTICIPACION_INSUFICIENTE",
                    "La cita debe agendarse con al menos " + ANTICIPACION_MINIMA.toHours() + " horas de anticipación.");
        }
    }

    private void exigirHorario(Medico medico, LocalDateTime inicio, LocalDateTime fin) {
        Horario horario = horarioService.buscar(medico.getId(), inicio.toLocalDate())
                .orElseThrow(() -> rechazo("MEDICO_NO_ATIENDE", medico.getNombre() + " no atiende ese día."));
        if (!horario.contiene(inicio, fin)) {
            throw rechazo("FUERA_DE_HORARIO", "%s atiende ese día de %s a %s y la cita de %d minutos debe caber completa."
                    .formatted(medico.getNombre(), horario.getHoraInicio(), horario.getHoraFin(),
                            medico.getEspecialidad().getDuracionCita().toMinutes()));
        }
    }

    /** Si otra persona tomó el cupo entre la consulta y el guardado, lo detiene la base de datos. */
    private Cita guardar(Cita cita) {
        try {
            return repositorio.saveAndFlush(cita);
        } catch (ConcurrencyFailureException e) {
            throw horaOcupada();
        } catch (DataIntegrityViolationException e) {
            String causa = String.valueOf(NestedExceptionUtils.getMostSpecificCause(e).getMessage());
            if (causa.contains(RESTRICCION_CRUCE)) {
                throw horaOcupada();
            }
            throw e;
        }
    }

    private Cita identificar(IdentificarCitaRequest solicitud) {
        return repositorio
                .findByCodigoAndPacienteDocumento(compactar(solicitud.codigo()), compactar(solicitud.documento()))
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "CITA_NO_ENCONTRADA",
                        "No encontramos una cita con ese documento y ese código."));
    }

    private static Paciente normalizar(PacienteRequest paciente) {
        return new Paciente(
                compactar(paciente.documento()),
                unirEspacios(paciente.nombres()),
                unirEspacios(paciente.apellidos()),
                soloDiezDigitos(paciente.telefono()),
                paciente.correo().strip().toLowerCase(Locale.ROOT),
                paciente.edad(),
                paciente.genero(),
                unirEspacios(paciente.eps()));
    }

    private static String unirEspacios(String texto) {
        return texto.strip().replaceAll("\\s+", " ");
    }

    /** Quita separadores y el indicativo 57: el teléfono siempre queda de 10 dígitos. */
    private static String soloDiezDigitos(String telefono) {
        String digitos = telefono.replaceAll("\\D", "");
        return digitos.substring(digitos.length() - 10);
    }

    private static String compactar(String texto) {
        return texto.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private static ReglaNegocioException horaOcupada() {
        return new ReglaNegocioException(HttpStatus.CONFLICT, "HORA_OCUPADA",
                "Esa hora ya está ocupada. Elija otra.");
    }

    private static ReglaNegocioException rechazo(String codigo, String mensaje) {
        return new ReglaNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, codigo, mensaje);
    }
}
