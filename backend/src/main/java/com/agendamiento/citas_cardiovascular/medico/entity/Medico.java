package com.agendamiento.citas_cardiovascular.medico.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Médico que atiende en Consulta Externa. Corresponde a la tabla {@code medico}.
 *
 * <p>Su correo es único sin distinguir mayúsculas (RN-10). La clave se guarda siempre como hash BCrypt.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Enumerated(EnumType.STRING)
    private Especialidad especialidad;

    private String correo;

    private String claveHash;

    public void asignarClave(String claveHash) {
        this.claveHash = claveHash;
    }
}
