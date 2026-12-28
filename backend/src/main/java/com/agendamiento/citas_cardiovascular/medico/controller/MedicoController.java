package com.agendamiento.citas_cardiovascular.medico.controller;

import com.agendamiento.citas_cardiovascular.medico.dto.MedicoResponse;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final MedicoService servicio;

    @GetMapping
    List<MedicoResponse> listar() {
        return servicio.listar().stream().map(MedicoResponse::de).toList();
    }
}
