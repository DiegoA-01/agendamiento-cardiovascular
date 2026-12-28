package com.agendamiento.citas_cardiovascular.medico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.repository.MedicoRepository;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MedicoServiceTest {

    @Mock
    private MedicoRepository repositorio;
    @InjectMocks
    private MedicoService servicio;

    @Test
    void buscaElCorreoSinImportarMayusculasNiEspacios() {
        Medico medico = Datos.general();
        when(repositorio.findByCorreo("general@citas.test")).thenReturn(Optional.of(medico));
        assertThat(servicio.buscarPorCorreo(" General@Citas.test ")).contains(medico);
    }

    @Test
    void avisaSiElMedicoNoExiste() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener(99L)).isInstanceOf(ReglaNegocioException.class);
    }
}
