# Instrucciones para agentes

Agenda de citas médicas. API en Spring Boot (`backend/`) e interfaz en React (`frontend/`).
La raíz solo tiene lo común: documentación, base de datos local, configuración y CI.
Lea `docs/requerimientos.md` antes de tocar reglas y `docs/base-conocimiento.md` antes de cambiar el diseño.

## Reglas que no se rompen

- Nunca versionar ni copiar el contenido de `.agents/docs/`: trae datos personales y credenciales.
- No usar datos reales de pacientes en pruebas, ejemplos ni capturas. Inventarlos.
- No escribir datos de pacientes, claves ni tokens en los registros.
- Nunca llamar `LocalDateTime.now()` sin el `Clock` inyectado.
- El esquema solo cambia con una migración nueva de Flyway. No editar una ya aplicada.
- Una regla de negocio nueva entra con su prueba y con su fila en los requerimientos.

## Convenciones

- Dominio y mensajes en español.
- Arquitectura: monolito modular. Cada tabla es un módulo (`medico`, `horario`, `cita`) con sus paquetes
  `controller`, `service`, `entity`, `repository` y `dto`. `autenticacion` y `compartido` no tienen tabla.
- Un módulo usa a otro solo por su servicio, nunca por su repositorio, y sin ciclos:
  `cita` → `horario` → `medico`. `ArquitecturaTest` lo comprueba.
- Los controladores solo traducen HTTP. Las reglas viven en los servicios.
- Lo importante lleva Javadoc (backend) o JSDoc (frontend): para qué sirve y por qué es así, no lo que el código ya dice.
- Rechazos de negocio: `ReglaNegocioException` con código estable y mensaje para el usuario.
- React: lo reutilizable va en `frontend/src/componentes`, las pantallas en `frontend/src/paginas`. Nada de `fetch` fuera de `frontend/src/api`.
- Commits convencionales. Ramas `feature/*` desde `develop`, integradas con `--no-ff`.

## Verificación

```
docker compose up -d postgres            # desde la raíz; sin "postgres" levanta todo
cd backend
./mvnw test                              # unitarias, sin base de datos
./mvnw verify                            # añade integración con PostgreSQL y cobertura
cd ../frontend
npm run lint && npm test && npm run build
```
