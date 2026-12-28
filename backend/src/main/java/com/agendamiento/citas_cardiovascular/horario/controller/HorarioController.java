package com.agendamiento.citas_cardiovascular.horario.controller;

import com.agendamiento.citas_cardiovascular.horario.dto.HorarioResponse;
import com.agendamiento.citas_cardiovascular.horario.service.HorarioService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Horario público de atención de cada médico. */
@RestController
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioService servicio;

    @GetMapping("/api/medicos/{medicoId}/horarios")
    List<HorarioResponse> listar(@PathVariable Long medicoId) {
        return servicio.listar(medicoId).stream().map(HorarioResponse::de).toList();
    }
}
