# Agenda de Consulta Externa

Aplicación web para programar, consultar y cancelar citas médicas del Instituto Cardiovascular.

- **Invitado:** entra sin cuenta, ve las horas libres y ocupadas, agenda, y consulta o cancela con documento y teléfono.
- **Médico:** ingresa con correo y contraseña, ve su propia agenda, deja observaciones, cancela y aprovecha las horas canceladas.

| Carpeta | Contenido |
|---|---|
| [`backend/`](backend) | API: Java 25, Spring Boot 4, Spring Data JPA, Flyway, JWT. Monolito modular |
| [`frontend/`](frontend) | Interfaz: React 19, TypeScript y Vite |
| [`docs/`](docs) | [Requerimientos](docs/requerimientos.md), [base de conocimiento](docs/base-conocimiento.md) y [bitácora de la sesión con el agente](docs/bitacora/2026-12-28-sesion-con-el-agente.md) |
| [`AGENTS.md`](AGENTS.md) | Instrucciones con las que trabaja el agente de IA |

## Arranque

Primero copie `.env.example` como `.env` y escriba un `JWT_SECRETO` de 32 caracteres o más.

### Con Docker

Solo necesita Docker. Construye las imágenes `citas-api` y `citas-web`, y levanta todo:

```
docker compose up -d --build --wait
```

Abra <http://localhost:8088>. Para apagarlo, `docker compose down`. Los datos se conservan;
`docker compose down -v` también los borra.

### Para desarrollar

Necesita JDK 25, Node 24 y Docker.

1. Inicie solo la base de datos: `docker compose up -d postgres`
2. Inicie la API: `cd backend` y `./mvnw spring-boot:run` (en Windows, `.\mvnw.cmd spring-boot:run`)
3. En otra terminal, inicie la interfaz: `cd frontend`, `npm install` y `npm run dev`
4. Abra <http://localhost:5173>

PostgreSQL queda en el puerto 5433 para no chocar con una instalación local.

### Médicos de ejemplo

`hernan.villamizar@citas.test`, `yolima.castellanos@citas.test`, `oscar.pinzon@citas.test` y
`marcela.afanador@citas.test`. Su clave es la de `MEDICOS_CLAVE_INICIAL` en el `.env` del primer arranque.

## Pruebas

| Qué | Dónde | Comando |
|---|---|---|
| Unitarias (JUnit y Mockito) y límites entre módulos | `backend` | `./mvnw test` |
| Lo anterior, más integración con PostgreSQL y cobertura | `backend` | `./mvnw verify` |
| Componentes y fechas | `frontend` | `npm test` |
| Funcionales, en Chrome y con todo encendido | `frontend` | `npm run test:funcionales` |

Las funcionales arrancan la API y la interfaz si no están encendidas. Para usar Edge: `NAVEGADOR=msedge`.
Para probar la instalación de Docker: `URL_WEB=http://localhost:8088`.
La integración continua corre las demás, el lint, la compilación y una búsqueda de secretos en el historial.
Está en GitHub Actions (`.github/workflows/ci.yml`) y en GitLab CI (`.gitlab-ci.yml`), con las mismas validaciones.

## API

| Método y ruta | Acceso | Uso |
|---|---|---|
| `GET /api/medicos` | Público | Médicos |
| `GET /api/medicos/{id}/horarios` | Público | Días y horas de atención |
| `GET /api/medicos/{id}/disponibilidad?fecha=` | Público | Horas del día y su estado |
| `POST /api/citas` | Público | Agendar |
| `POST /api/citas/consulta` | Documento y teléfono | Ver las próximas citas |
| `POST /api/citas/{id}/cancelacion` | Documento y teléfono | Cancelar una cita |
| `POST /api/auth/login` | Público | Ingreso del médico |
| `GET /api/agenda?desde=&hasta=` | Token | Agenda propia, hasta 31 días |
| `POST /api/agenda/citas/{id}/cancelacion` | Token | Cancelar una cita propia |
| `POST /api/agenda/citas/{id}/observacion` | Token | Dejar una observación o informar una novedad |
| `POST /api/agenda/citas/{id}/adelanto` | Token | Adelantar una cita a una hora libre |
| `POST /api/agenda/citas` | Token | Agendar a un paciente en la agenda propia |

Los errores siguen RFC 9457 (`application/problem+json`) y añaden un `codigo` estable.
