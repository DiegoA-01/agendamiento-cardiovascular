package com.agendamiento.citas_cardiovascular.integracion;

import static com.agendamiento.citas_cardiovascular.Datos.LUNES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** La API completa contra PostgreSQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("pruebas")
class CitasIT {

    private static final String DOCTOR = "oscar.pinzon@citas.test";
    private static final String PACIENTE = """
            {"documento": "10.200.300", "nombres": "Paciente", "apellidos": "De Prueba", "telefono": "300 000 0000",
             "correo": "paciente@citas.test", "edad": 34, "genero": "FEMENINO", "eps": "EPS De Prueba"}""";
    private static final String OTRA_DOCTORA = "marcela.afanador@citas.test";

    @TestConfiguration
    static class Configuracion {
        @Bean
        @Primary
        RelojAjustable relojAjustable() {
            return new RelojAjustable();
        }
    }

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private RelojAjustable reloj;

    private long medicoId;

    @BeforeEach
    void preparar() {
        jdbc.update("DELETE FROM cita");
        reloj.ponerEn(LUNES.atTime(5, 0));
        medicoId = jdbc.queryForObject("SELECT id FROM medico WHERE correo = ?", Long.class, DOCTOR);
    }

    @Test
    void laHoraAgendadaApareceOcupadaYAlCancelarVuelveAQuedarLibre() throws Exception {
        Integer id = JsonPath.read(cuerpo(agendar(LUNES.atTime(8, 0)).andExpect(status().isCreated())), "$.id");

        disponibilidad().andExpect(jsonPath("$[0].estado").value("OCUPADO"))
                .andExpect(jsonPath("$[1].estado").value("DISPONIBLE"))
                .andExpect(content().string(Matchers.not(Matchers.containsString("10200300"))));
        agendar(LUNES.atTime(8, 0)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("HORA_OCUPADA"));
        agendar(LUNES.atTime(8, 20)).andExpect(status().isConflict());
        agendar(LUNES.atTime(8, 30)).andExpect(status().isCreated());

        enviar("/api/citas/" + id + "/cancelacion", identificacion("10200300", "3000000000"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CANCELADA"));
        disponibilidad().andExpect(jsonPath("$[0].estado").value("DISPONIBLE"));
        agendar(LUNES.atTime(8, 0)).andExpect(status().isCreated());
    }

    @Test
    void deVariasReservasSimultaneasSoloEntraUna() throws Exception {
        List<Callable<Integer>> reservas = IntStream.range(0, 12)
                .<Callable<Integer>>mapToObj(i -> () ->
                        agendar(LUNES.atTime(9, 0)).andReturn().getResponse().getStatus())
                .toList();
        try (ExecutorService hilos = Executors.newFixedThreadPool(12)) {
            List<Integer> estados = hilos.invokeAll(reservas).stream().map(Future::resultNow).toList();
            assertThat(estados).containsOnlyOnce(201).hasSize(12);
            assertThat(estados.stream().filter(estado -> estado == 409)).hasSize(11);
        }
    }

    @Test
    void conDocumentoYTelefonoSeVenLasCitasProximasSinDatosPersonales() throws Exception {
        agendar(LUNES.atTime(8, 0));
        Integer id = JsonPath.read(cuerpo(agendar(LUNES.atTime(9, 0))), "$.id");

        enviar("/api/citas/consulta", identificacion("10.200.300", "+57 300 000 0000")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Paciente"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Control"))));
        for (String ajena : List.of(
                identificacion("99999999", "3000000000"), identificacion("10200300", "3110000000"))) {
            enviar("/api/citas/consulta", ajena).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
            enviar("/api/citas/" + id + "/cancelacion", ajena).andExpect(status().isNotFound());
        }
        enviar("/api/citas/consulta", "{\"documento\": \"10200300\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['telefono']").exists());

        reloj.ponerEn(LUNES.atTime(8, 5));
        enviar("/api/citas/consulta", identificacion("10200300", "3000000000")).andExpect(jsonPath("$[*].id").value(Matchers.contains(id)));
    }

    @Test
    void losDatosInvalidosSeSenalanPorCampo() throws Exception {
        enviar("/api/citas", """
                {"medicoId": %d, "inicio": "2026-03-30T08:00:00",
                 "paciente": {"documento": "1", "nombres": "", "telefono": "300 000 0000", "edad": 130}}""".formatted(medicoId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['paciente.documento']").exists())
                .andExpect(jsonPath("$.errores['paciente.nombres']").exists())
                .andExpect(jsonPath("$.errores['paciente.edad']").exists())
                .andExpect(jsonPath("$.errores['paciente.genero']").exists())
                .andExpect(jsonPath("$.errores['motivo']").exists())
                .andExpect(jsonPath("$.errores['paciente.telefono']").doesNotExist());
    }

    @Test
    void unaSolicitudIlegibleDaUnMensajeClaro() throws Exception {
        enviar("/api/citas", "{").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_ILEGIBLE"));
    }

    @Test
    void medicosYHorariosSonPublicosYNoExponenElCorreo() throws Exception {
        mvc.perform(get("/api/medicos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(content().string(Matchers.not(Matchers.containsString("@"))));
        mvc.perform(get("/api/medicos/{id}/horarios", medicoId)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].dia").value(Matchers.contains(1, 3, 5)));
    }

    @Test
    void laAgendaExigeToken() throws Exception {
        mvc.perform(get("/api/agenda").param("desde", LUNES.toString()).param("hasta", LUNES.toString()))
                .andExpect(status().isUnauthorized());
        for (String ruta : List.of("/1/cancelacion", "/1/observacion", "/1/adelanto", "")) {
            mvc.perform(post("/api/agenda/citas" + ruta)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    void elMedicoVeYCancelaSoloSusCitas() throws Exception {
        agendar(LUNES.atTime(8, 0));
        String propio = ingresar(DOCTOR);
        String ajeno = ingresar(OTRA_DOCTORA);

        agenda(ajeno).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        Integer id = JsonPath.read(cuerpo(agenda(propio)
                .andExpect(jsonPath("$[0].paciente.documento").value("10200300"))
                .andExpect(jsonPath("$[0].paciente.genero").value("FEMENINO"))
                .andExpect(jsonPath("$[0].paciente.edad").value(34))
                .andExpect(jsonPath("$[0].motivo").value("Control de prueba"))), "$[0].id");

        cancelar(ajeno, id).andExpect(status().isNotFound());
        cancelar(propio, id).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CANCELADA"));
        cancelar(propio, id).andExpect(status().isConflict());
    }

    @Test
    void siElPacienteNoLlegaElMedicoLoAnotaYLaHoraSigueOcupada() throws Exception {
        agendar(LUNES.atTime(8, 0));
        reloj.ponerEn(LUNES.atTime(8, 10));
        String token = ingresar(DOCTOR);
        Integer id = JsonPath.read(cuerpo(agenda(token)), "$[0].id");
        String novedad = "{\"novedad\": \"NO_ASISTIO\", \"observacion\": \"No se presentó\"}";

        comoMedico(ingresar(OTRA_DOCTORA), "/api/agenda/citas/" + id + "/observacion", novedad)
                .andExpect(status().isNotFound());
        comoMedico(token, "/api/agenda/citas/" + id + "/observacion", novedad)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NO_ASISTIO"))
                .andExpect(jsonPath("$.observacion").value("No se presentó"));

        disponibilidad().andExpect(jsonPath("$[0].estado").value("OCUPADO"));
        comoMedico(token, "/api/agenda/citas", nuevaCita("08:30")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("ANTICIPACION_INSUFICIENTE"));
    }

    @Test
    void elMedicoAprovechaUnaHoraCanceladaConDosHorasDeAnticipacion() throws Exception {
        for (int hora = 8; hora <= 10; hora++) {
            agendar(LUNES.atTime(hora, 0));
        }
        String token = ingresar(DOCTOR);
        List<Integer> ids = JsonPath.read(cuerpo(agenda(token)), "$[*].id");
        String alasOcho = "{\"inicio\": \"2026-03-30T08:00:00\"}";

        comoMedico(token, "/api/agenda/citas/" + ids.get(1) + "/adelanto", alasOcho)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("HORA_OCUPADA"));
        cancelar(token, ids.get(0)).andExpect(status().isOk());
        comoMedico(token, "/api/agenda/citas/" + ids.get(1) + "/adelanto", alasOcho)
                .andExpect(status().isOk()).andExpect(jsonPath("$.fin").value("2026-03-30T08:30:00"));
        comoMedico(token, "/api/agenda/citas", nuevaCita("09:00")).andExpect(status().isCreated());
        comoMedico(token, "/api/agenda/citas", nuevaCita("09:00")).andExpect(status().isConflict());
    }

    @Test
    void elInvitadoNoVeLaObservacion() throws Exception {
        agendar(LUNES.atTime(8, 0));
        String token = ingresar(DOCTOR);
        Integer id = JsonPath.read(cuerpo(agenda(token)), "$[0].id");
        comoMedico(token, "/api/agenda/citas/" + id + "/observacion", "{\"observacion\": \"Nota reservada\"}")
                .andExpect(status().isOk());
        enviar("/api/citas/consulta", identificacion("10200300", "3000000000")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("reservada"))));
    }

    @Test
    void elTokenDejaDeServirCuandoVence() throws Exception {
        String token = ingresar(DOCTOR);
        reloj.ponerEn(LUNES.atTime(5, 9, 59));
        agenda(token).andExpect(status().isOk());
        reloj.ponerEn(LUNES.atTime(5, 10, 1));
        agenda(token).andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenAlteradoNoSirve() throws Exception {
        String[] partes = ingresar(DOCTOR).split("\\.");
        agenda(partes[0] + "." + partes[1] + "." + new StringBuilder(partes[2]).reverse())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dosMedicosNoCompartenCorreoNiCambiandoMayusculas() {
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO medico (nombre, especialidad, correo) VALUES ('Repetido', 'CARDIOLOGIA', ?)",
                DOCTOR.toUpperCase(Locale.ROOT)))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void laClaveEquivocadaNoEntra() throws Exception {
        login(DOCTOR, "otra-clave").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("CREDENCIALES_INVALIDAS"));
    }

    private ResultActions agendar(LocalDateTime inicio) throws Exception {
        return enviar("/api/citas", """
                {"medicoId": %d, "inicio": "%s",
                 "motivo": "Control de prueba",
                 "paciente": %s}""".formatted(medicoId, inicio, PACIENTE));
    }

    private ResultActions disponibilidad() throws Exception {
        return mvc.perform(get("/api/medicos/{id}/disponibilidad", medicoId).param("fecha", LUNES.toString()));
    }

    private ResultActions login(String correo, String clave) throws Exception {
        return enviar("/api/auth/login", "{\"correo\": \"%s\", \"clave\": \"%s\"}".formatted(correo, clave));
    }

    private String ingresar(String correo) throws Exception {
        return JsonPath.read(cuerpo(login(correo, "clave-de-pruebas").andExpect(status().isOk())), "$.token");
    }

    private ResultActions agenda(String token) throws Exception {
        return mvc.perform(get("/api/agenda").header("Authorization", "Bearer " + token)
                .param("desde", LUNES.toString()).param("hasta", LUNES.plusDays(6).toString()));
    }

    private ResultActions cancelar(String token, Integer id) throws Exception {
        return mvc.perform(post("/api/agenda/citas/{id}/cancelacion", id).header("Authorization", "Bearer " + token));
    }

    private static String nuevaCita(String hora) {
        return """
                {"inicio": "2026-03-30T%s:00", "motivo": "Control de prueba", "paciente": %s}""".formatted(hora, PACIENTE);
    }

    private ResultActions comoMedico(String token, String ruta, String json) throws Exception {
        return mvc.perform(post(ruta).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions enviar(String ruta, String json) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String identificacion(String documento, String telefono) {
        return "{\"documento\": \"%s\", \"telefono\": \"%s\"}".formatted(documento, telefono);
    }

    private static String cuerpo(ResultActions respuesta) throws Exception {
        return respuesta.andReturn().getResponse().getContentAsString();
    }
}
