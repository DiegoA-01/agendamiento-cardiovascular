package com.agendamiento.citas_cardiovascular.autenticacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agendamiento.citas_cardiovascular.Datos;
import com.agendamiento.citas_cardiovascular.autenticacion.dto.LoginRequest;
import com.agendamiento.citas_cardiovascular.autenticacion.dto.SesionResponse;
import com.agendamiento.citas_cardiovascular.autenticacion.service.AutenticacionService;
import com.agendamiento.citas_cardiovascular.autenticacion.service.TokenService;
import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AutenticacionServiceTest {

    @Mock
    private MedicoService medicoService;
    @Mock
    private PasswordEncoder codificador;
    @Mock
    private TokenService tokenService;

    private final Medico medico = Datos.general();
    private AutenticacionService servicio;

    @BeforeEach
    void preparar() {
        when(codificador.encode(anyString())).thenReturn("señuelo");
        servicio = new AutenticacionService(medicoService, codificador, tokenService);
        medico.asignarClave("hash");
    }

    @Test
    void entregaUnTokenConVencimiento() {
        Instant expira = Instant.parse("2026-03-30T12:00:00Z");
        when(medicoService.buscarPorCorreo("m@citas.test")).thenReturn(Optional.of(medico));
        when(codificador.matches("buena", "hash")).thenReturn(true);
        when(tokenService.emitir(medico)).thenReturn(new TokenService.Token("token", expira));

        SesionResponse sesion = servicio.ingresar(new LoginRequest("m@citas.test", "buena"));

        assertThat(sesion.token()).isEqualTo("token");
        assertThat(sesion.expiraEn()).isEqualTo(expira);
        assertThat(sesion.medico().id()).isEqualTo(1L);
    }

    @Test
    void rechazaLaClaveEquivocada() {
        when(medicoService.buscarPorCorreo("m@citas.test")).thenReturn(Optional.of(medico));
        assertRechazo(new LoginRequest("m@citas.test", "mala"));
    }

    @Test
    void unCorreoDesconocidoTambienComparaUnHash() {
        when(medicoService.buscarPorCorreo("x@citas.test")).thenReturn(Optional.empty());
        assertRechazo(new LoginRequest("x@citas.test", "clave"));
        verify(codificador).matches(eq("clave"), eq("señuelo"));
    }

    private void assertRechazo(LoginRequest solicitud) {
        assertThatThrownBy(() -> servicio.ingresar(solicitud))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El correo o la contraseña no son correctos.");
        verify(tokenService, never()).emitir(any());
    }
}
