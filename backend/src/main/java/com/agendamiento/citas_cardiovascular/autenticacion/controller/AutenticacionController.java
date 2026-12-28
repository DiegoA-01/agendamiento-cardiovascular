package com.agendamiento.citas_cardiovascular.autenticacion.controller;

import com.agendamiento.citas_cardiovascular.autenticacion.dto.LoginRequest;
import com.agendamiento.citas_cardiovascular.autenticacion.dto.SesionResponse;
import com.agendamiento.citas_cardiovascular.autenticacion.service.AutenticacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AutenticacionController {

    private final AutenticacionService servicio;

    @PostMapping("/api/auth/login")
    SesionResponse ingresar(@Valid @RequestBody LoginRequest solicitud) {
        return servicio.ingresar(solicitud);
    }
}
