package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Un valor vacío solo incumple el patrón: así cada campo tiene siempre un único mensaje. */
public record PacienteRequest(
        @NotNull(message = "Escriba el documento.")
        @Pattern(regexp = "(?:[A-Za-z0-9][ .-]?){5,15}", message = "Escriba el documento: de 5 a 15 letras o números.")
        String documento,
        @NotNull(message = "Escriba el nombre completo.")
        @Pattern(regexp = "\\s*\\S.{3,118}\\S\\s*", message = "Escriba el nombre completo: de 5 a 120 letras.")
        String nombre,
        @NotNull(message = "Escriba el teléfono.")
        @Pattern(regexp = "\\+?(?:[ -]?\\d){7,13}", message = "Escriba el teléfono: de 7 a 13 números.")
        String telefono) {
}
