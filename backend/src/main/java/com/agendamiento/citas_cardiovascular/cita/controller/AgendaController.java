package com.agendamiento.citas_cardiovascular.cita.controller;

import com.agendamiento.citas_cardiovascular.cita.dto.AdelantarCitaRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.AgendarPacienteRequest;
import com.agendamiento.citas_cardiovascular.cita.dto.CitaAgendaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.CitaResponse;
import com.agendamiento.citas_cardiovascular.cita.dto.ObservacionRequest;
import com.agendamiento.citas_cardiovascular.cita.service.CitaService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rutas privadas del médico: ver su agenda, cancelar, dejar observaciones y usar las horas libres. Exigen un token vigente.
 *
 * <p>El médico se obtiene del token y nunca de un parámetro, así nadie puede pedir la agenda de otro.
 */
@RestController
@RequestMapping("/api/agenda")
@RequiredArgsConstructor
public class AgendaController {

    private final CitaService citas;

    @GetMapping
    List<CitaAgendaResponse> consultar(
            @AuthenticationPrincipal Jwt token, @RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return citas.agenda(medicoId(token), desde, hasta).stream().map(CitaAgendaResponse::de).toList();
    }

    @PostMapping("/citas/{citaId}/cancelacion")
    CitaAgendaResponse cancelar(@AuthenticationPrincipal Jwt token, @PathVariable Long citaId) {
        return CitaAgendaResponse.de(citas.cancelarComoMedico(medicoId(token), citaId));
    }

    @PostMapping("/citas/{citaId}/observacion")
    CitaAgendaResponse observar(
            @AuthenticationPrincipal Jwt token,
            @PathVariable Long citaId,
            @Valid @RequestBody ObservacionRequest solicitud) {
        return CitaAgendaResponse.de(citas.observar(medicoId(token), citaId, solicitud));
    }

    @PostMapping("/citas/{citaId}/adelanto")
    CitaAgendaResponse adelantar(
            @AuthenticationPrincipal Jwt token,
            @PathVariable Long citaId,
            @Valid @RequestBody AdelantarCitaRequest solicitud) {
        return CitaAgendaResponse.de(citas.adelantar(medicoId(token), citaId, solicitud));
    }

    @PostMapping("/citas")
    @ResponseStatus(HttpStatus.CREATED)
    CitaResponse programar(@AuthenticationPrincipal Jwt token, @Valid @RequestBody AgendarPacienteRequest solicitud) {
        return citas.programarComoMedico(medicoId(token), solicitud);
    }

    private static Long medicoId(Jwt token) {
        return Long.valueOf(token.getSubject());
    }
}
