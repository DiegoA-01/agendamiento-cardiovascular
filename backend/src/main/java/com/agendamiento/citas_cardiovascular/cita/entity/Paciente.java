package com.agendamiento.citas_cardiovascular.cita.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Datos del paciente tal como se dieron al agendar.
 *
 * <p>Van dentro de la cita y no en una tabla propia: así un invitado no puede ver ni cambiar los datos de otra
 * persona con solo escribir su documento.
 */
@Embeddable
public record Paciente(
        @Column(name = "paciente_documento") String documento,
        @Column(name = "paciente_nombres") String nombres,
        @Column(name = "paciente_apellidos") String apellidos,
        @Column(name = "paciente_telefono") String telefono,
        @Column(name = "paciente_correo") String correo,
        @Column(name = "paciente_edad") Integer edad,
        @Column(name = "paciente_genero") @Enumerated(EnumType.STRING) Genero genero,
        @Column(name = "paciente_eps") String eps) {

    /** No se imprime: son datos personales. */
    @Override
    public String toString() {
        return "Paciente[reservado]";
    }
}
