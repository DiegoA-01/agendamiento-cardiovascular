package com.agendamiento.citas_cardiovascular.cita.entity;

import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Reserva de un rato del médico para un paciente. Corresponde a la tabla {@code cita}.
 *
 * <p>Guarda {@code medicoId} y no el objeto médico, para que los módulos no dependan de sus entidades.
 * No tiene métodos para cambiar campos sueltos: solo cambia con {@link #cancelar}, {@link #observar}
 * y {@link #adelantar}, que protegen sus reglas.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;

    private Long medicoId;

    private LocalDateTime inicio;

    private LocalDateTime fin;

    @Enumerated(EnumType.STRING)
    private EstadoCita estado;

    @Embedded
    private Paciente paciente;

    private String motivo;

    private LocalDateTime creadaEn;

    private LocalDateTime canceladaEn;

    /** Nota del médico. El paciente no la ve. */
    private String observacion;

    public Cita(String codigo, Long medicoId, LocalDateTime inicio, LocalDateTime fin,
            Paciente paciente, String motivo, LocalDateTime creadaEn) {
        this.codigo = codigo;
        this.medicoId = medicoId;
        this.inicio = inicio;
        this.fin = fin;
        this.paciente = paciente;
        this.motivo = motivo;
        this.creadaEn = creadaEn;
        this.estado = EstadoCita.PROGRAMADA;
    }

    /**
     * Cancela la cita. No se borra: queda en la historia y deja libre la hora (RN-03).
     *
     * @param ahora momento de la cancelación, en hora de Bogotá
     * @throws ReglaNegocioException si ya estaba cancelada o si su hora ya empezó
     */
    public void cancelar(LocalDateTime ahora) {
        if (estado == EstadoCita.CANCELADA) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "CITA_YA_CANCELADA", "Esta cita ya estaba cancelada.");
        }
        exigirProgramada();
        if (!inicio.isAfter(ahora)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "CITA_YA_INICIADA",
                    "La hora de esta cita ya pasó, así que no se puede cancelar.");
        }
        estado = EstadoCita.CANCELADA;
        canceladaEn = ahora;
    }

    /**
     * Deja la observación del médico y, si hubo novedad, libera la hora (RN-12).
     *
     * @param novedad por qué no se atendió, o nulo para dejar solo la observación
     * @throws ReglaNegocioException si se informa una novedad antes de la hora o de una cita que ya no está programada
     */
    public void observar(Novedad novedad, String observacion, LocalDateTime ahora) {
        if (novedad != null) {
            exigirProgramada();
            if (inicio.isAfter(ahora)) {
                throw new ReglaNegocioException(HttpStatus.CONFLICT, "CITA_NO_INICIADA",
                        "Todavía no es la hora de esta cita.");
            }
            estado = novedad.getEstado();
        }
        this.observacion = observacion;
    }

    /**
     * Pasa la cita a una hora anterior del mismo día y conserva su duración (RN-13).
     *
     * @throws ReglaNegocioException si ya empezó, si no está programada o si la hora nueva no es anterior
     */
    public void adelantar(LocalDateTime nuevoInicio, LocalDateTime ahora) {
        exigirProgramada();
        if (!inicio.isAfter(ahora)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "CITA_YA_INICIADA",
                    "La hora de esta cita ya empezó, así que no se puede adelantar.");
        }
        if (!nuevoInicio.isBefore(inicio) || !nuevoInicio.toLocalDate().equals(inicio.toLocalDate())) {
            throw new ReglaNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "NO_ES_ADELANTO",
                    "Elija una hora anterior del mismo día.");
        }
        fin = nuevoInicio.plus(Duration.between(inicio, fin));
        inicio = nuevoInicio;
    }

    private void exigirProgramada() {
        if (estado != EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "CITA_NO_PROGRAMADA",
                    "Esta cita ya no está programada.");
        }
    }

    /** Se cruzan si comparten al menos un instante. Tocarse en el borde no es cruce (RN-02). */
    public boolean seCruzaCon(LocalDateTime otroInicio, LocalDateTime otroFin) {
        return inicio.isBefore(otroFin) && fin.isAfter(otroInicio);
    }
}
