package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PacienteRequest(
        @NotBlank(message = "Escriba el documento.")
        @Pattern(regexp = "(?:[A-Za-z0-9][ .-]?){5,15}", message = "Use entre 5 y 15 letras o números.")
        String documento,
        @NotBlank(message = "Escriba el nombre completo.")
        @Size(min = 5, max = 120, message = "Escriba el nombre completo, entre 5 y 120 letras.")
        String nombre,
        @NotBlank(message = "Escriba el teléfono.")
        @Pattern(regexp = "\\+?(?:[ -]?\\d){7,13}", message = "Escriba un teléfono de 7 a 13 números.")
        String telefono) {
}
