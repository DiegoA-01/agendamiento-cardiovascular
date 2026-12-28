package com.agendamiento.citas_cardiovascular.autenticacion.service;

import com.agendamiento.citas_cardiovascular.autenticacion.dto.LoginRequest;
import com.agendamiento.citas_cardiovascular.autenticacion.dto.SesionResponse;
import com.agendamiento.citas_cardiovascular.compartido.error.ReglaNegocioException;
import com.agendamiento.citas_cardiovascular.medico.dto.MedicoResponse;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.service.MedicoService;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Ingreso del médico con correo y contraseña. */
@Service
public class AutenticacionService {

    private final MedicoService medicoService;
    private final PasswordEncoder codificador;
    private final TokenService tokenService;
    private final String hashSenuelo;

    public AutenticacionService(
            MedicoService medicoService, PasswordEncoder codificador, TokenService tokenService) {
        this.medicoService = medicoService;
        this.codificador = codificador;
        this.tokenService = tokenService;
        this.hashSenuelo = codificador.encode(UUID.randomUUID().toString());
    }

    /**
     * Comprueba las credenciales y entrega un token que vence.
     *
     * <p>Si el correo no existe, igual compara la clave contra un hash de señuelo. Así la respuesta tarda lo mismo
     * y no revela qué correos están registrados.
     *
     * @throws ReglaNegocioException con estado 401 y el mismo mensaje, falle el correo o la contraseña
     */
    public SesionResponse ingresar(LoginRequest solicitud) {
        Medico medico = medicoService.buscarPorCorreo(solicitud.correo()).orElse(null);
        // Siempre se compara un hash: así el tiempo de respuesta no revela si el correo existe.
        String hash = medico == null || medico.getClaveHash() == null ? hashSenuelo : medico.getClaveHash();
        if (!codificador.matches(solicitud.clave(), hash) || medico == null) {
            throw new ReglaNegocioException(
                    HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "El correo o la contraseña no son correctos.");
        }
        TokenService.Token token = tokenService.emitir(medico);
        return new SesionResponse(token.valor(), token.expiraEn(), MedicoResponse.de(medico));
    }
}
