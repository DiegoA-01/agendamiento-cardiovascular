package com.agendamiento.citas_cardiovascular.horario.repository;

import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code horario}. Solo lo usa este módulo. */
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    List<Horario> findByMedicoId(Long medicoId);

    Optional<Horario> findByMedicoIdAndDia(Long medicoId, DayOfWeek dia);
}
