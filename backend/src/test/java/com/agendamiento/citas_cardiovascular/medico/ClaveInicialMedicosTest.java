package com.agendamiento.citas_cardiovascular.medico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.repository.MedicoRepository;
import com.agendamiento.citas_cardiovascular.medico.service.ClaveInicialMedicos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ClaveInicialMedicosTest {

    @Mock
    private MedicoRepository repositorio;
    @Mock
    private PasswordEncoder codificador;

    @Test
    void cifraLaClaveDeQuienNoTiene() {
        Medico medico = Datos.general();
        when(repositorio.findByClaveHashIsNull()).thenReturn(List.of(medico));
        when(codificador.encode("inicial")).thenReturn("cifrada");
        new ClaveInicialMedicos(repositorio, codificador, "inicial").run(null);
        assertThat(medico.getClaveHash()).isEqualTo("cifrada");
    }

    @Test
    void sinClaveConfiguradaNoAsignaNada() {
        when(repositorio.findByClaveHashIsNull()).thenReturn(List.of(Datos.general()));
        new ClaveInicialMedicos(repositorio, codificador, "").run(null);
        verify(codificador, never()).encode(any());
    }
}
