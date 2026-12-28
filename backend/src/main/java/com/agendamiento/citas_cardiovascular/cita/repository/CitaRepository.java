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
     * Citas programadas del médico que ocupan algún instante del rango. Las demás dejaron la hora libre.
     *
     * <p>Compara el rato completo y no solo la hora de inicio: dos ratos se cruzan si cada uno empieza antes de
     * que termine el otro. Las que solo se tocan en el borde no cuentan (RN-02).
     */
    @Query("""
            select c from Cita c
            where c.medicoId = :medicoId and c.estado = PROGRAMADA
              and c.inicio < :hasta and c.fin > :desde
            order by c.inicio
            """)
    List<Cita> buscarCruces(Long medicoId, LocalDateTime desde, LocalDateTime hasta);

    List<Cita> findByMedicoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
            Long medicoId, LocalDateTime desde, LocalDateTime hasta);

    List<Cita> findByPacienteDocumentoAndPacienteTelefonoAndEstadoAndInicioAfterOrderByInicio(
            String documento, String telefono, EstadoCita estado, LocalDateTime ahora);

    /** Impide que un invitado llegue a la cita de otra persona cambiando el número. */
    Optional<Cita> findByIdAndPacienteDocumentoAndPacienteTelefono(Long id, String documento, String telefono);

    /** Impide que un médico llegue a la cita de otro cambiando el número. */
    Optional<Cita> findByIdAndMedicoId(Long id, Long medicoId);
}
