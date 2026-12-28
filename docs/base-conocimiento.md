# Base de conocimiento

## Glosario

- **Cita:** reserva de un rato del médico para un paciente. Estados: `PROGRAMADA`, `CANCELADA`, `NO_ASISTIO`, `LLEGO_TARDE`.
  Solo la programada ocupa la hora.
- **Cupo:** bloque del horario. Estados: `DISPONIBLE`, `OCUPADO`, `SIN_ANTICIPACION`.
- **Novedad:** motivo por el que una cita no se atendió. Libera la hora.
- **Invitado:** quien agenda sin iniciar sesión, sea el paciente o la auxiliar.

## Decisiones técnicas

1. **El cruce se impide dos veces.** El servicio consulta y da un mensaje claro. La restricción de
   exclusión `cita_sin_cruce` de PostgreSQL lo garantiza si dos personas agendan a la vez.
2. **Fechas como `LocalDateTime` en hora de Bogotá.** Hay una sola sede y Colombia no cambia de hora.
   El "ahora" sale siempre de un `Clock` inyectado, lo que permite probar las reglas con hora fija.
3. **Los datos del paciente van en la cita.** Sin tabla de pacientes, un invitado no puede
   sobrescribir ni descubrir los datos de otra persona con solo escribir su documento.
4. **El documento viaja en el cuerpo de un POST,** nunca en la dirección, para que no quede en registros ni
   en el historial del navegador.
5. **JWT solo para médicos,** firmado con HS256 y con vencimiento. Un invitado no recibe token.
   No hay token de renovación: al vencer se vuelve a ingresar.
6. **El médico sale del token,** nunca de un parámetro. Pedir una cita ajena responde 404.
7. **En Docker, nginx sirve la interfaz y reenvía `/api`.** Comparten dirección, así que no hace falta CORS,
   y ni la API ni sus claves quedan expuestas fuera de la red de Docker.

## Datos de la agenda anterior

Sirven solo para entender el problema. Tienen fechas en varios formatos, estados con mayúsculas
mezcladas, duraciones y teléfonos vacíos, y un cruce real. No se importan ni se versionan.

## Datos sensibles

El motivo de consulta y la observación del médico son datos de salud. Solo los ve el médico de la cita: no aparecen en la disponibilidad,
en la consulta del invitado ni en los registros. Antes de producción, el área debe definir el texto de
autorización de tratamiento de datos personales (Ley 1581 de 2012).

## Límites conocidos

- El invitado se identifica solo con su documento: quien lo conozca puede ver y cancelar sus citas próximas.
  No hay límite de consultas, así que se podrían probar documentos en serie.
- El ingreso no limita intentos fallidos. Debe resolverse antes de producción.
- Un token emitido sigue siendo válido hasta vencer, aunque el médico cierre sesión.

## Criterios de la interfaz

- Un solo botón (`Boton`), de 180 × 44 en escritorio. En el celular ocupa el ancho de su contenedor.
- Lo que interrumpe el recorrido va en la ventana flotante (`Dialogo`): datos del paciente, ingreso del médico,
  detalle y cancelación. En el celular sube desde abajo. Tocar afuera no la cierra, para no perder lo escrito.
- El color de acento solo marca la acción principal y lo elegido. Las horas ocupadas van en gris y tachadas.
- Se revisa a 1440, 768, 390 y 320 píxeles de ancho.

## Arquitectura: monolito modular

Un solo desplegable, dividido en un módulo por tabla. Las relaciones entre módulos se guardan por
identificador (`medicoId`) y no como entidades enlazadas, para que ninguno dependa del modelo interno de otro.

| Módulo | Tabla | Depende de |
|---|---|---|
| `medico` | `medico` | |
| `horario` | `horario` | `medico` |
| `cita` | `cita` | `horario`, `medico` |
| `autenticacion` | | `medico` |
| `compartido` | | |
