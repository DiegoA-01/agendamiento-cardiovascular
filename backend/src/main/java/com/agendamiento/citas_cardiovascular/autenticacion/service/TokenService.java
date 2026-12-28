package com.agendamiento.citas_cardiovascular.autenticacion.service;

import com.agendamiento.citas_cardiovascular.autenticacion.config.JwtConfig;
import com.agendamiento.citas_cardiovascular.autenticacion.config.JwtPropiedades;
import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Emite el JWT del médico.
 *
 * <p>El token lleva solo el identificador del médico y su vencimiento, sin datos personales: cualquiera que lo
 * tenga puede leer su contenido, aunque no modificarlo.
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder codificador;
    private final JwtPropiedades propiedades;
    private final Clock reloj;

    /** Token firmado que vence según {@code JWT_DURACION} (RN-11). No se renueva: al vencer se ingresa de nuevo. */
    public Token emitir(Medico medico) {
        Instant ahora = reloj.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant expiraEn = ahora.plus(propiedades.duracion());
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(JwtConfig.EMISOR)
                .subject(medico.getId().toString())
                .issuedAt(ahora)
                .expiresAt(expiraEn)
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return new Token(codificador.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue(), expiraEn);
    }

    /** Token ya firmado y el momento en que deja de servir. */
    public record Token(String valor, Instant expiraEn) {
    }
}
