package com.agendamiento.citas_cardiovascular.cita.service;

import com.agendamiento.citas_cardiovascular.cita.dto.AdelantarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.AtenderPacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.CitaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.IdentificacionRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.ObservacionRequest;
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

/**
 * Reglas para agendar, consultar y cancelar citas.
 *
 * <p>Aquí se decide si una cita se acepta. Los controladores solo traducen HTTP, así que toda regla nueva
 * sobre citas debe entrar en esta clase. Los códigos RN-xx están en {@code docs/requerimientos.md}.
 */
@Service
@RequiredArgsConstructor
public class CitaService {

    /** Tiempo mínimo entre el momento de agendar y el inicio de la cita (RN-01). */
    public static final Duration ANTICIPACION_MINIMA = Duration.ofHours(2);

    /** Evita que una sola consulta traiga toda la historia de un médico. */
    private static final int MAXIMO_DIAS_AGENDA = 31;

    /** Nombre de la restricción de PostgreSQL que impide dos citas cruzadas. Ver {@code V1__esquema.sql}. */
    private static final String RESTRICCION_CRUCE = "cita_sin_cruce";

    private final CitaRepository repositorio;
    private final MedicoService medicoService;
    private final HorarioService horarioService;
    private final Clock reloj;

    /**
     * Agenda una cita si cumple todas las reglas.
     *
     * <p>Valida en este orden: anticipación, horario del médico y cruce con otras citas. La hora final la calcula
     * el sistema según la especialidad, por eso no se recibe en la solicitud.
     *
     * @param solicitud médico, hora de inicio, datos del paciente y motivo
     * @return la cita creada
     * @throws ReglaNegocioException si alguna regla no se cumple, con el motivo explicado para la persona
     */
    @Transactional
    public CitaResponse programar(ProgramarCitaRequest solicitud) {
        Medico medico = medicoService.obtener(solicitud.medicoId());
        LocalDateTime ahora = LocalDateTime.now(reloj);
        LocalDateTime inicio = solicitud.inicio().truncatedTo(ChronoUnit.MINUTES);

        exigirAnticipacion(inicio, ahora);
        return crear(medico, inicio, solicitud.paciente(), solicitud.motivo(), ahora);
    }

    /**
     * Agenda a un paciente que el médico va a atender en una hora libre, por ejemplo la de alguien que no llegó.
     *
     * <p>Cumple las mismas reglas que {@link #programar}, menos la anticipación: el paciente ya está presente.
     *
     * @throws ReglaNegocioException si la hora ya terminó, está fuera del turno o está ocupada
     */
    @Transactional
    public CitaResponse atenderEnHoraLibre(Long medicoId, AtenderPacienteRequest solicitud) {
        Medico medico = medicoService.obtener(medicoId);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        LocalDateTime inicio = solicitud.inicio().truncatedTo(ChronoUnit.MINUTES);

        exigirSinTerminar(inicio.plus(medico.getEspecialidad().getDuracionCita()), ahora);
        return crear(medico, inicio, solicitud.paciente(), solicitud.motivo(), ahora);
    }

    /**
     * Guarda la observación del médico. Si informa que el paciente no llegó o llegó tarde, la hora queda libre.
     *
     * @throws ReglaNegocioException si la cita es de otro médico o si la novedad no corresponde
     */
    @Transactional
    public Cita observar(Long medicoId, Long citaId, ObservacionRequest solicitud) {
        Cita cita = deLaAgenda(medicoId, citaId);
        cita.observar(solicitud.novedad(), solicitud.observacion().strip(), LocalDateTime.now(reloj));
        return cita;
    }

    /**
     * Adelanta una cita a una hora libre anterior del mismo día.
     *
     * <p>No exige anticipación: el médico lo acuerda antes con el paciente.
     *
     * @throws ReglaNegocioException si la hora ya terminó, está fuera del turno o está ocupada
     */
    @Transactional
    public Cita adelantar(Long medicoId, Long citaId, AdelantarCitaRequest solicitud) {
        Cita cita = deLaAgenda(medicoId, citaId);
        LocalDateTime ahora = LocalDateTime.now(reloj);

        cita.adelantar(solicitud.inicio().truncatedTo(ChronoUnit.MINUTES), ahora);
        exigirSinTerminar(cita.getFin(), ahora);
        exigirHorario(medicoService.obtener(medicoId), cita.getInicio(), cita.getFin());
        return guardar(cita);
    }

    /**
     * Citas próximas de un paciente, de la más cercana a la más lejana.
     *
     * <p>Si el documento o el teléfono no coinciden devuelve una lista vacía, sin decir cuál falló.
     */
    @Transactional(readOnly = true)
    public List<CitaResponse> consultar(IdentificacionRequest solicitud) {
        return repositorio.findByPacienteDocumentoAndPacienteTelefonoAndEstadoAndInicioAfterOrderByInicio(
                        compactar(solicitud.documento()),
                        soloDiezDigitos(solicitud.telefono()),
                        EstadoCita.PROGRAMADA,
                        LocalDateTime.now(reloj))
                .stream()
                .map(cita -> CitaResponse.de(cita, medicoService.obtener(cita.getMedicoId())))
                .toList();
    }

    /**
     * Cancela la cita del invitado y deja libre la hora.
     *
     * @throws ReglaNegocioException si la cita no existe o es de otra persona; ambos casos responden igual
     */
    @Transactional
    public CitaResponse cancelarComoInvitado(Long citaId, IdentificacionRequest solicitud) {
        Cita cita = repositorio.findByIdAndPacienteDocumentoAndPacienteTelefono(
                        citaId, compactar(solicitud.documento()), soloDiezDigitos(solicitud.telefono()))
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "CITA_NO_ENCONTRADA",
                        "No encontramos esa cita con ese documento y ese teléfono."));
        cita.cancelar(LocalDateTime.now(reloj));
        return CitaResponse.de(cita, medicoService.obtener(cita.getMedicoId()));
    }

    /**
     * Cancela una cita de la agenda del médico.
     *
     * @param medicoId médico que inició sesión, tomado de su token
     * @param citaId cita que quiere cancelar
     * @throws ReglaNegocioException si la cita no existe o es de otro médico; ambos casos responden igual
     */
    @Transactional
    public Cita cancelarComoMedico(Long medicoId, Long citaId) {
        Cita cita = deLaAgenda(medicoId, citaId);
        cita.cancelar(LocalDateTime.now(reloj));
        return cita;
    }

    /**
     * Citas de un médico entre dos fechas, ambas incluidas, también las canceladas.
     *
     * @throws ReglaNegocioException si el rango está invertido o pasa de 31 días
     */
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

    private Cita deLaAgenda(Long medicoId, Long citaId) {
        return repositorio.findByIdAndMedicoId(citaId, medicoId).orElseThrow(() -> new ReglaNegocioException(
                HttpStatus.NOT_FOUND, "CITA_NO_ENCONTRADA", "No encontramos esa cita en su agenda."));
    }

    /** Pasos comunes a toda cita nueva: horario, cruces y guardado. */
    private CitaResponse crear(
            Medico medico, LocalDateTime inicio, PacienteRequest paciente, String motivo, LocalDateTime ahora) {
        LocalDateTime fin = inicio.plus(medico.getEspecialidad().getDuracionCita());
        exigirHorario(medico, inicio, fin);
        if (!repositorio.buscarCruces(medico.getId(), inicio, fin).isEmpty()) {
            throw horaOcupada();
        }
        Cita cita = new Cita(
                medico.getId(), inicio, fin, normalizar(paciente), motivo.strip(), ahora);
        return CitaResponse.de(guardar(cita), medico);
    }

    /** Una hora que ya empezó se puede aprovechar mientras no haya terminado. */
    private void exigirSinTerminar(LocalDateTime fin, LocalDateTime ahora) {
        if (!fin.isAfter(ahora)) {
            throw rechazo("HORA_TERMINADA", "Esa hora ya terminó. Elija otra.");
        }
    }

    /** RN-01. Exactamente dos horas se acepta. Una hora pasada tiene su propio mensaje. */
    private void exigirAnticipacion(LocalDateTime inicio, LocalDateTime ahora) {
        if (inicio.isBefore(ahora)) {
            throw rechazo("FECHA_PASADA", "Esa hora ya pasó. Elija una más adelante.");
        }
        if (inicio.isBefore(ahora.plus(ANTICIPACION_MINIMA))) {
            throw rechazo("ANTICIPACION_INSUFICIENTE",
                    "La cita debe agendarse con al menos " + ANTICIPACION_MINIMA.toHours() + " horas de anticipación.");
        }
    }

    /** RN-05. El médico debe atender ese día y la cita debe caber completa en su turno. */
    private void exigirHorario(Medico medico, LocalDateTime inicio, LocalDateTime fin) {
        Horario horario = horarioService.buscar(medico.getId(), inicio.toLocalDate())
                .orElseThrow(() -> rechazo("MEDICO_NO_ATIENDE", medico.getNombre() + " no atiende ese día."));
        if (!horario.contiene(inicio, fin)) {
            throw rechazo("FUERA_DE_HORARIO", "%s atiende ese día de %s a %s y la cita de %d minutos debe caber completa."
                    .formatted(medico.getNombre(), horario.getHoraInicio(), horario.getHoraFin(),
                            medico.getEspecialidad().getDuracionCita().toMinutes()));
        }
    }

    /**
     * Guarda la cita y traduce el rechazo de la base de datos.
     *
     * <p>Dos personas pueden pasar la revisión de cruces al mismo tiempo. En ese caso PostgreSQL deja guardar
     * solo una, y a la otra se le informa que la hora ya está ocupada.
     */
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

    /** Deja los datos en un formato único, para poder buscarlos y compararlos después. */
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

    /** Deja el documento igual, aunque se escriba con puntos, guiones o minúsculas. */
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
