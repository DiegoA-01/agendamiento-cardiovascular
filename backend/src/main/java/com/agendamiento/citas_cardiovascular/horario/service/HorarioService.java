package com.agendamiento.citas_cardiovascular.horario.service;

import com.agendamiento.citas_cardiovascular.horario.entity.Horario;
import com.agendamiento.citas_cardiovascular.horario.repository.HorarioRepository;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HorarioService {

    private final HorarioRepository repositorio;
    private final MedicoService medicoService;

    public List<Horario> listar(Long medicoId) {
        medicoService.obtener(medicoId);
        return repositorio.findByMedicoId(medicoId).stream()
                .sorted(Comparator.comparing(Horario::getDia))
                .toList();
    }

    public Optional<Horario> buscar(Long medicoId, LocalDate fecha) {
        return repositorio.findByMedicoIdAndDia(medicoId, fecha.getDayOfWeek());
    }
}
