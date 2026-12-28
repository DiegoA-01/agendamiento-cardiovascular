package com.agendamiento.citas_cardiovascular.cita.repository;

import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    /** Citas del médico que ocupan algún instante del rango, sin las del estado excluido. */
    @Query("""
            select c from Cita c
            where c.medicoId = :medicoId and c.estado <> :excluido
              and c.inicio < :hasta and c.fin > :desde
            order by c.inicio
            """)
    List<Cita> buscarCruces(Long medicoId, LocalDateTime desde, LocalDateTime hasta, EstadoCita excluido);

    List<Cita> findByMedicoIdAndInicioGreaterThanEqualAndInicioLessThanOrderByInicio(
            Long medicoId, LocalDateTime desde, LocalDateTime hasta);

    Optional<Cita> findByCodigoAndPacienteDocumento(String codigo, String documento);

    Optional<Cita> findByIdAndMedicoId(Long id, Long medicoId);
}
