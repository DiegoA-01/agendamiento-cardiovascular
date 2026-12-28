package com.agendamiento.citas_cardiovascular.medico.repository;

import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code medico}. Solo lo usa este módulo. */
public interface MedicoRepository extends JpaRepository<Medico, Long> {

    List<Medico> findAllByOrderByEspecialidadDescNombre();

    Optional<Medico> findByCorreo(String correo);

    List<Medico> findByClaveHashIsNull();
}
