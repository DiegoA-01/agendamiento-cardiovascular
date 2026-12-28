package com.agendamiento.citas_cardiovascular.cita.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Datos del paciente tal como se dieron al agendar. */
@Embeddable
public record Paciente(
        @Column(name = "paciente_documento") String documento,
        @Column(name = "paciente_nombre") String nombre,
        @Column(name = "paciente_telefono") String telefono) {
}
