package com.agendamiento.citas_cardiovascular.cita.repository;

import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Acceso a la tabla {@code cita}. Solo lo usa este módulo. */
public interface CitaRepository extends JpaRepository<Cita, Long> {

    /**
     * Citas del médico que ocupan algún instante del rango.
     *
     * <p>Compara el rato completo y no solo la hora de inicio: dos ratos se cruzan si cada uno empieza antes de
     * que termine el otro. Las que solo se tocan en el borde no cuentan (RN-02).
     *
     * @param excluido estado que no ocupa la hora, normalmente {@code CANCELADA}
     */
    @Query("""
            select c from Cita c
            where c.medicoId = :medicoId and c.estado <> :excluido
              and c.inicio < :hasta and c.fin > :desde
            order by c.inicio
            """)
    List<Cita> buscarCruces(Long medicoId, LocalDateTime desde, LocalDateTime hasta, EstadoCita excluido);

    List<Cita> findByMedicoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
            Long medicoId, LocalDateTime desde, LocalDateTime hasta);

    /** Exige las dos llaves del invitado a la vez. */
    Optional<Cita> findByCodigoAndPacienteDocumento(String codigo, String documento);

    /** Impide que un médico llegue a la cita de otro cambiando el número. */
    Optional<Cita> findByIdAndMedicoId(Long id, Long medicoId);
}
