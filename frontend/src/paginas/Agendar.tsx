import { useState, type FormEvent } from 'react';
import { api, ErrorApi } from '../api/cliente';
import type { Cita, Horario, Paciente } from '../api/tipos';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Campo } from '../componentes/Campo';
import { Carga } from '../componentes/Carga';
import { FichaCita } from '../componentes/FichaCita';
import { ListaMedicos } from '../componentes/ListaMedicos';
import { RejillaCupos } from '../componentes/RejillaCupos';
import { SelectorSemana } from '../componentes/SelectorSemana';
import { ahoraEnBogota, diaDeSemana, fechaLarga, hora, hoyEnBogota, mayusculaInicial, sumarDias } from '../utilidades/fechas';
import { useRecurso } from '../utilidades/useRecurso';

const REFRESCAR_CUPOS_MS = 30_000;
const SIN_DATOS: Paciente = { documento: '', nombre: '', telefono: '' };

function siguienteDiaDeAtencion(desde: string, horarios: Horario[]): string {
  const dias = Array.from({ length: 7 }, (_, i) => sumarDias(desde, i));
  return dias.find((dia) => horarios.some((turno) => turno.dia === diaDeSemana(dia))) ?? desde;
}

export function Agendar() {
  const hoy = hoyEnBogota();
  const [medicoElegido, setMedicoElegido] = useState<number>();
  const [fechaElegida, setFechaElegida] = useState<string>();
  const [inicio, setInicio] = useState<string>();
  const [paciente, setPaciente] = useState(SIN_DATOS);
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);
  const [cita, setCita] = useState<Cita>();

  const medicos = useRecurso('medicos', api.medicos);
  const medicoId = medicoElegido ?? medicos.datos?.[0]?.id;
  const medico = medicos.datos?.find(({ id }) => id === medicoId);
  const horarios = useRecurso(medicoId ? `horarios-${medicoId}` : null, () => api.horarios(medicoId!));
  const fecha = fechaElegida ?? (horarios.datos ? siguienteDiaDeAtencion(hoy, horarios.datos) : hoy);
  const cupos = useRecurso(
    horarios.datos ? `cupos-${medicoId}-${fecha}` : null,
    () => api.disponibilidad(medicoId!, fecha),
    REFRESCAR_CUPOS_MS,
  );

  const libres = cupos.datos?.filter((cupo) => cupo.estado === 'DISPONIBLE').length ?? 0;
  // Si alguien tomó la hora mientras se llenaban los datos, deja de estar elegida.
  const horaElegida = cupos.datos?.find((cupo) => cupo.inicio === inicio && cupo.estado === 'DISPONIBLE')?.inicio;

  function bloqueo(dia: string) {
    if (dia < hoy) return 'ya pasó';
    if (horarios.datos && !horarios.datos.some((turno) => turno.dia === diaDeSemana(dia))) return 'no atiende';
    return undefined;
  }

  function elegirMedico(id: number) {
    setMedicoElegido(id);
    setFechaElegida(undefined);
    setInicio(undefined);
    setError(undefined);
  }

  function elegirFecha(dia: string) {
    setFechaElegida(dia);
    setInicio(undefined);
    setError(undefined);
  }

  function escribir(campo: keyof Paciente) {
    return (evento: { target: { value: string } }) => setPaciente({ ...paciente, [campo]: evento.target.value });
  }

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    if (!medicoId || !horaElegida) return;
    setEnviando(true);
    setError(undefined);
    try {
      setCita(await api.programar(medicoId, horaElegida, paciente));
      setPaciente(SIN_DATOS);
      setInicio(undefined);
    } catch (causa) {
      setError(causa as ErrorApi);
    } finally {
      setEnviando(false);
      void cupos.recargar();
    }
  }

  if (cita) return <Confirmacion cita={cita} alAgendarOtra={() => setCita(undefined)} />;

  if (medicos.error && !medicos.datos) {
    return (
      <>
        <h1>Agendar cita</h1>
        <Aviso tipo="error" accion={<Boton variante="secundario" onClick={medicos.recargar}>Reintentar</Boton>}>
          {medicos.error.message}
        </Aviso>
      </>
    );
  }

  return (
    <>
      <h1>Agendar cita</h1>
      <div className="agendar">
        <section className="panel">
          <h2>Médico</h2>
          {medicos.datos ? (
            <ListaMedicos medicos={medicos.datos} elegido={medicoId} alElegir={elegirMedico} />
          ) : (
            <Carga filas={4} />
          )}
        </section>

        <section className="panel" aria-label="Día y hora">
          <h2>Día y hora</h2>
          <SelectorSemana fecha={fecha} hoy={hoy} alCambiar={elegirFecha} bloqueo={bloqueo} />
          <p className="cupos-resumen" aria-live="polite">
            <strong>{mayusculaInicial(fechaLarga(fecha))}</strong>
            {cupos.datos && <span>{libres === 1 ? '1 hora disponible' : `${libres} horas disponibles`}</span>}
          </p>
          {cupos.datos ? (
            <RejillaCupos cupos={cupos.datos} elegido={horaElegida} alElegir={setInicio} />
          ) : cupos.error || horarios.error ? (
            <Aviso
              tipo="error"
              accion={
                <Boton variante="secundario" onClick={horarios.error ? horarios.recargar : cupos.recargar}>
                  Reintentar
                </Boton>
              }
            >
              {(cupos.error ?? horarios.error)?.message}
            </Aviso>
          ) : (
            <Carga filas={12} clase="cupo" />
          )}
          {cupos.datos?.some((cupo) => cupo.estado === 'SIN_ANTICIPACION' && cupo.inicio > ahoraEnBogota()) && (
            <p className="campo-ayuda">Las citas se agendan con al menos 2 horas de anticipación.</p>
          )}
          {cupos.datos && libres === 0 && horarios.datos && (
            <Aviso
              accion={
                <Boton
                  variante="secundario"
                  onClick={() => elegirFecha(siguienteDiaDeAtencion(sumarDias(fecha, 1), horarios.datos!))}
                >
                  Ver el siguiente día
                </Boton>
              }
            >
              No quedan horas este día.
            </Aviso>
          )}
        </section>

        <section className="panel">
          <h2>Paciente</h2>
          <form onSubmit={enviar} noValidate>
            <Campo
              etiqueta="Documento"
              autoComplete="off"
              value={paciente.documento}
              onChange={escribir('documento')}
              error={error?.errores['paciente.documento']}
            />
            <Campo
              etiqueta="Nombre completo"
              autoComplete="name"
              value={paciente.nombre}
              onChange={escribir('nombre')}
              error={error?.errores['paciente.nombre']}
            />
            <Campo
              etiqueta="Teléfono"
              type="tel"
              autoComplete="tel"
              value={paciente.telefono}
              onChange={escribir('telefono')}
              error={error?.errores['paciente.telefono']}
            />
            <div className="resumen">
              {horaElegida && medico ? (
                <p>
                  <strong>{hora(horaElegida)}</strong>
                  {mayusculaInicial(fechaLarga(horaElegida))}, con {medico.nombre}. Dura {medico.duracionMinutos}{' '}
                  minutos.
                </p>
              ) : (
                <p>Elija una hora disponible para agendar.</p>
              )}
            </div>
            {error && <Aviso tipo="error">{error.message}</Aviso>}
            <Boton type="submit" disabled={!horaElegida} ocupado={enviando}>
              {enviando ? 'Agendando…' : 'Agendar cita'}
            </Boton>
          </form>
        </section>
      </div>
    </>
  );
}

function Confirmacion({ cita, alAgendarOtra }: { cita: Cita; alAgendarOtra: () => void }) {
  return (
    <div className="angosta">
      <h1>Cita agendada</h1>
      <Aviso tipo="exito">Guarde el código. Lo necesita, junto con el documento, para consultar o cancelar la cita.</Aviso>
      <section className="panel">
        <FichaCita cita={cita} />
      </section>
      <Boton variante="secundario" onClick={alAgendarOtra}>
        Agendar otra cita
      </Boton>
    </div>
  );
}
