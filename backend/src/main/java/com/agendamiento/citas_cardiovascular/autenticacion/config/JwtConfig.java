package com.agendamiento.citas_cardiovascular.autenticacion.config;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Firma y verificación de los JWT con una clave secreta (HS256).
 *
 * <p>Un token se acepta solo si la firma es válida, lo emitió esta aplicación y no ha vencido.
 */
@Configuration
@EnableConfigurationProperties(JwtPropiedades.class)
public class JwtConfig {

    public static final String EMISOR = "citas-cardiovascular";

    @Bean
    JwtEncoder codificadorJwt(JwtPropiedades propiedades) {
        return NimbusJwtEncoder.withSecretKey(llave(propiedades)).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder decodificadorJwt(JwtPropiedades propiedades, Clock reloj) {
        NimbusJwtDecoder decodificador =
                NimbusJwtDecoder.withSecretKey(llave(propiedades)).macAlgorithm(MacAlgorithm.HS256).build();
        JwtTimestampValidator vigencia = new JwtTimestampValidator(Duration.ZERO);
        vigencia.setClock(reloj);
        decodificador.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(vigencia, new JwtIssuerValidator(EMISOR)));
        return decodificador;
    }

    private static SecretKey llave(JwtPropiedades propiedades) {
        return new SecretKeySpec(propiedades.secreto().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
