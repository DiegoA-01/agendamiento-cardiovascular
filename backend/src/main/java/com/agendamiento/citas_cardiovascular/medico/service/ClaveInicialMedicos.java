package com.agendamiento.citas_cardiovascular.medico.service;

import com.agendamiento.citas_cardiovascular.medico.entity.Medico;
import com.agendamiento.citas_cardiovascular.medico.repository.MedicoRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Al arrancar, asigna la clave inicial a los médicos que aún no tienen una.
 *
 * <p>La toma de {@code MEDICOS_CLAVE_INICIAL}, para que ninguna clave quede escrita en el código ni en las
 * migraciones. Nunca cambia una clave existente.
 */
@Slf4j
@Component
public class ClaveInicialMedicos implements ApplicationRunner {

    private final MedicoRepository repositorio;
    private final PasswordEncoder codificador;
    private final String claveInicial;

    public ClaveInicialMedicos(
            MedicoRepository repositorio,
            PasswordEncoder codificador,
            @Value("${app.medicos.clave-inicial}") String claveInicial) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.claveInicial = claveInicial;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        List<Medico> sinClave = repositorio.findByClaveHashIsNull();
        if (sinClave.isEmpty()) {
            return;
        }
        if (claveInicial.isBlank()) {
            log.warn("Hay {} médicos sin clave y MEDICOS_CLAVE_INICIAL está vacía: no podrán ingresar.", sinClave.size());
            return;
        }
        sinClave.forEach(medico -> medico.asignarClave(codificador.encode(claveInicial)));
        repositorio.saveAll(sinClave);
    }
}
