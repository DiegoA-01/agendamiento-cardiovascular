package com.agendamiento.citas_cardiovascular.medico.service;

import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.repository.MedicoRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Consulta de médicos. Es la única puerta de los demás módulos hacia la tabla {@code medico}. */
@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository repositorio;

    public List<Medico> listar() {
        return repositorio.findAllByOrderByEspecialidadDescNombre();
    }

    /** @throws ReglaNegocioException con estado 404 si no existe */
    public Medico obtener(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new ReglaNegocioException(
                HttpStatus.NOT_FOUND, "MEDICO_NO_ENCONTRADO", "No encontramos ese médico."));
    }

    /** Busca sin importar mayúsculas ni espacios. Lo usa el ingreso. */
    public Optional<Medico> buscarPorCorreo(String correo) {
        return repositorio.findByCorreo(correo.strip().toLowerCase(Locale.ROOT));
    }
}
