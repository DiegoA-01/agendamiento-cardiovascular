package com.agendamiento.citas_cardiovascular.cita.controller;

import com.agendamiento.citas_cardiovascular.cita.dto.CitaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.CupoResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.IdentificarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.ProgramarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.service.CitaService;
import com.agendamiento.citas_cardiovascular.cita.service.DisponibilidadService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Operaciones del invitado. Documento y código van en el cuerpo para no quedar en la dirección. */
@RestController
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citas;
    private final DisponibilidadService disponibilidad;

    @GetMapping("/api/medicos/{medicoId}/disponibilidad")
    List<CupoResponse> disponibilidad(@PathVariable Long medicoId, @RequestParam LocalDate fecha) {
        return disponibilidad.consultar(medicoId, fecha);
    }

    @PostMapping("/api/citas")
    @ResponseStatus(HttpStatus.CREATED)
    CitaResponse programar(@Valid @RequestBody ProgramarCitaRequest solicitud) {
        return citas.programar(solicitud);
    }

    @PostMapping("/api/citas/consulta")
    CitaResponse consultar(@Valid @RequestBody IdentificarCitaRequest solicitud) {
        return citas.consultar(solicitud);
    }

    @PostMapping("/api/citas/cancelacion")
    CitaResponse cancelar(@Valid @RequestBody IdentificarCitaRequest solicitud) {
        return citas.cancelarComoInvitado(solicitud);
    }
}
