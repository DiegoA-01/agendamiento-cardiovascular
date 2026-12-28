package com.agendamiento.citas_cardiovascular.cita.entity;

import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Reserva de un rato del médico para un paciente. Corresponde a la tabla {@code cita}.
 *
 * <p>Guarda {@code medicoId} y no el objeto médico, para que los módulos no dependan de sus entidades.
 * No tiene métodos para cambiar campos sueltos: solo cambia con {@link #cancelar}.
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
        if (!inicio.isAfter(ahora)) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "CITA_YA_INICIADA",
                    "La hora de esta cita ya pasó, así que no se puede cancelar.");
        }
        estado = EstadoCita.CANCELADA;
        canceladaEn = ahora;
    }

    /** Se cruzan si comparten al menos un instante. Tocarse en el borde no es cruce (RN-02). */
    public boolean seCruzaCon(LocalDateTime otroInicio, LocalDateTime otroFin) {
        return inicio.isBefore(otroFin) && fin.isAfter(otroInicio);
    }
}
