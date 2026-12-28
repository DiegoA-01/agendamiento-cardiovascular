# Requerimientos: agenda de Consulta Externa

Derivados del acta del 12 de marzo de 2026, del correo de coordinación del 19 de marzo de 2026,
del archivo de la agenda anterior y de las decisiones tomadas al construir el producto.
Cuando dos fuentes se contradicen, manda la más reciente.

## Reglas de negocio

| Id | Regla | Origen |
|---|---|---|
| RN-01 | Entre el momento de agendar y el inicio de la cita hay mínimo **2 horas**. Exactamente 2 horas se acepta. No aplica cuando el médico usa una hora libre (RN-13). | Correo (reemplaza los 30 minutos del acta) |
| RN-02 | Un médico no tiene dos citas que se crucen, ni un minuto. Se compara la duración completa. Una cita puede empezar justo cuando termina la anterior. | Acta |
| RN-03 | Una cita cancelada libera el cupo. También la de un paciente que no asistió o llegó tarde y no se atendió. Solo la programada lo ocupa. | Acta (canceladas) y decisión de producto |
| RN-04 | La duración la fija el sistema: 20 minutos en medicina general, 30 en cardiología. | Acta |
| RN-05 | La cita cabe completa en el horario del médico, en un día en que atiende. Terminar a la hora de cierre es válido. | Acta |
| RN-06 | Todo rechazo explica el motivo en lenguaje claro. | Acta |
| RN-07 | Del paciente se guardan nombres, apellidos, documento, teléfono, correo, edad, género, EPS y motivo de consulta. Todos son obligatorios. | Acta (documento, nombre y teléfono) y decisión de producto |
| RN-08 | Las fechas y horas son las de Bogotá (`America/Bogota`). | Decisión de producto |
| RN-09 | El teléfono es colombiano y de 10 números: celular que empieza por 3 o fijo que empieza por 60. Se acepta con +57. | Decisión de producto |
| RN-10 | El correo de cada médico es único, sin distinguir mayúsculas. | Decisión de producto |
| RN-11 | La sesión del médico vence a los 10 minutos de ingresar. | Decisión de producto |
| RN-12 | El médico puede dejar una observación en cualquier cita suya. Desde la hora de la cita puede marcar «Llegó tarde» o «No asistió», con observación obligatoria. El paciente no la ve. | Decisión de producto |
| RN-13 | Mientras una hora libre no haya terminado, el médico puede adelantar a ella una cita posterior del mismo día o atender a otra persona. Se respetan el turno y los cruces. | Decisión de producto |

### Horarios

| Médico | Especialidad | Días | Horario |
|---|---|---|---|
| Hernán Villamizar | Medicina general | Lunes a viernes | 7:00 a 13:00 |
| Yolima Castellanos | Medicina general | Lunes a viernes | 13:00 a 19:00 |
| Óscar Pinzón | Cardiología | Lunes, miércoles y viernes | 8:00 a 12:00 |
| Marcela Afanador | Cardiología | Martes y jueves | 14:00 a 18:00 |

## Historias

- **HU-01 Agendar como invitado.** Sin iniciar sesión, elijo médico, día y hora, escribo los datos del
  paciente y recibo la confirmación.
- **HU-02 Ver la disponibilidad.** Veo todas las horas del médico en un día. Las agendadas aparecen
  ocupadas y no se pueden elegir. No se muestra quién las ocupa.
- **HU-03 Consultar y cancelar mi cita.** Con mi documento veo mis próximas citas y las cancelo.
- **HU-04 Ingresar como médico.** Con correo y contraseña. La sesión vence.
- **HU-05 Ver mi agenda.** Como médico veo mis citas, con los datos del paciente. No veo las de otros.
- **HU-06 Cancelar una cita de mi agenda.** Como médico.
- **HU-07 Anotar qué pasó con la cita.** Como médico dejo una observación e informo si el paciente no llegó o llegó tarde.
- **HU-08 Aprovechar la hora libre.** Como médico adelanto una cita o atiendo a otra persona.

## Decisiones y supuestos

| Tema | Decisión |
|---|---|
| Acceso de invitado | El acta dejaba el portal del paciente para otra fase. Se adelantó por decisión de producto. Sirve también para la auxiliar. |
| Consulta del invitado | Solo pide el documento, porque el código se olvidaba. Como el documento no es secreto, se muestran solo las citas próximas y sin datos de la persona. **Riesgo aceptado:** quien conozca un documento puede ver esas horas y cancelarlas. |
| Cancelación | Se permite hasta la hora de inicio. Las fuentes no fijan un plazo. |
| Horas ofrecidas | La interfaz ofrece bloques de la duración de la especialidad desde el inicio del turno. |

## Preguntas abiertas para el área

1. ¿Se atiende en festivos? Hoy no se bloquean.
2. ¿Un mismo paciente puede tener dos citas a la misma hora con médicos distintos? Hoy se permite.
3. ¿Hay un plazo mínimo para cancelar?
4. ¿Cuántos minutos de tolerancia tiene un paciente que llega tarde? Hoy lo decide el médico.
5. ¿Se exige un segundo dato, como el teléfono, para consultar o cancelar?

## Fuera de alcance

Recordatorios por mensaje de texto o WhatsApp, envío a facturación, migración de la agenda anterior,
y recuperación de contraseña.
