package com.agendamiento.citas_cardiovascular.autenticacion.dto;

import com.agendamiento.citas_cardiovascular.medico.dto.MedicoResponse;
import java.time.Instant;

public record SesionResponse(String token, Instant expiraEn, MedicoResponse medico) {
}
