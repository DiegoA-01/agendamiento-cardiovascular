import { useEffect, useState } from 'react';
import { Navigate } from 'react-router';
import { api, ErrorApi } from '../api/cliente';
import type { CitaAgenda, Sesion } from '../api/tipos';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Carga } from '../componentes/Carga';
import { ConfirmarCancelacion } from '../componentes/ConfirmarCancelacion';
import { DetalleCita } from '../componentes/DetalleCita';
import { EstadoCita } from '../componentes/EstadoCita';
import { Marco } from '../componentes/Marco';
import { SelectorSemana } from '../componentes/SelectorSemana';
import { useSesion } from '../sesion/Sesion';
import {
  ahoraEnBogota,
  fechaLarga,
  hora,
  hoyEnBogota,
  lunesDe,
  mayusculaInicial,
  sumarDias,
} from '../utilidades/fechas';
import { nombreCompleto, resumenPaciente } from '../utilidades/paciente';
import { useRecurso } from '../utilidades/useRecurso';

const REFRESCAR_AGENDA_MS = 60_000;

export function AgendaMedico() {
  const { sesion, salir } = useSesion();
  if (!sesion) return <Navigate to="/" replace />;
  return (
    <Marco
      inicio="/medico"
      cuenta={
        <>
          <span>{sesion.medico.nombre}</span>
          <Boton variante="secundario" onClick={salir}>
            Cerrar sesión
          </Boton>
        </>
      }
    >
      <Agenda sesion={sesion} />
    </Marco>
  );
}

function Agenda({ sesion }: { sesion: Sesion }) {
  const { vencer } = useSesion();
  const hoy = hoyEnBogota();
  const [fecha, setFecha] = useState(hoy);
  const [porCancelar, setPorCancelar] = useState<CitaAgenda>();
  const [abierta, setAbierta] = useState<CitaAgenda>();
  const lunes = lunesDe(fecha);

  const semana = useRecurso(
    `agenda-${sesion.medico.id}-${lunes}`,
    () => api.agenda(sesion.token, lunes, sumarDias(lunes, 6)),
    REFRESCAR_AGENDA_MS,
  );

  useEffect(() => {
    if (semana.error?.estado === 401) vencer();
  }, [semana.error, vencer]);

  const programadas = (dia: string) =>
    semana.datos?.filter((cita) => cita.estado === 'PROGRAMADA' && cita.inicio.startsWith(dia)).length ?? 0;
  // Las canceladas van al final: el médico necesita ver primero a quién atiende.
  const delDia = (semana.datos ?? [])
    .filter((cita) => cita.inicio.startsWith(fecha))
    .sort((a, b) => Number(a.estado === 'CANCELADA') - Number(b.estado === 'CANCELADA'));
  const totalSemana = semana.datos?.filter((cita) => cita.estado === 'PROGRAMADA').length ?? 0;
  const ahora = ahoraEnBogota();
  const proxima = delDia.find((cita) => cita.estado === 'PROGRAMADA' && cita.fin > ahora);

  async function cancelar(cita: CitaAgenda) {
    try {
      await api.cancelarDeAgenda(sesion.token, cita.id);
    } catch (causa) {
      if ((causa as ErrorApi).estado === 401) vencer();
      throw causa;
    }
    await semana.recargar();
  }

  return (
    <>
      <div className="titulo">
        <div>
          <h1>Mi agenda</h1>
          <p>{sesion.medico.especialidad}, citas de {sesion.medico.duracionMinutos} minutos</p>
        </div>
        {fecha !== hoy && (
          <Boton variante="secundario" onClick={() => setFecha(hoy)}>
            Ir a hoy
          </Boton>
        )}
      </div>

      {semana.error && (
        <Aviso tipo="error" accion={<Boton variante="secundario" onClick={semana.recargar}>Reintentar</Boton>}>
          {semana.error.message}
        </Aviso>
      )}

      <section className="panel" aria-label="Semana">
        <SelectorSemana
          fecha={fecha}
          hoy={hoy}
          alCambiar={setFecha}
          permitePasado
          detalle={(dia) => (semana.datos ? `${programadas(dia)} ${programadas(dia) === 1 ? 'cita' : 'citas'}` : '…')}
        />
      </section>

      <dl className="cifras">
        <div>
          <dt>{fecha === hoy ? 'Próxima cita de hoy' : 'Primera cita del día'}</dt>
          <dd>{proxima ? hora(proxima.inicio) : '—'}</dd>
        </div>
        <div>
          <dt>Citas del día</dt>
          <dd>{semana.datos ? programadas(fecha) : '—'}</dd>
        </div>
        <div>
          <dt>Citas de la semana</dt>
          <dd>{semana.datos ? totalSemana : '—'}</dd>
        </div>
      </dl>

      <section className="panel">
        <h2>{mayusculaInicial(fechaLarga(fecha))}</h2>
        {semana.cargando && <Carga filas={3} />}
        {semana.datos && delDia.length === 0 && <p className="vacio">No hay citas para este día.</p>}
        {delDia.length > 0 && (
          <table className="agenda">
            <thead>
              <tr>
                <th scope="col">Hora</th>
                <th scope="col">Paciente</th>
                <th scope="col">Motivo de consulta</th>
                <th scope="col">EPS</th>
                <th scope="col">Estado</th>
                <th scope="col">
                  <span className="solo-lector">Acción</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {delDia.map((cita) => (
                <tr key={cita.id} data-estado={cita.estado} data-proxima={cita === proxima || undefined}>
                  <td data-campo="hora">
                    <b>{hora(cita.inicio)}</b>
                    <small>a {hora(cita.fin)}</small>
                  </td>
                  <td data-campo="paciente">
                    <b>{nombreCompleto(cita.paciente)}</b>
                    <small>{resumenPaciente(cita.paciente)}</small>
                  </td>
                  <td data-campo="motivo">
                    <span>{cita.motivo ?? '—'}</span>
                  </td>
                  <td data-campo="eps">{cita.paciente.eps ?? '—'}</td>
                  <td data-campo="estado">
                    <EstadoCita estado={cita.estado} />
                  </td>
                  <td data-campo="accion">
                    <Boton
                      variante="secundario"
                      aria-label={`Ver los datos de ${nombreCompleto(cita.paciente)}`}
                      onClick={() => setAbierta(cita)}
                    >
                      Ver datos
                    </Boton>
                    {cita.estado === 'PROGRAMADA' && cita.inicio > ahora && (
                      <Boton
                        variante="peligro"
                        aria-label={`Cancelar la cita de ${nombreCompleto(cita.paciente)}`}
                        onClick={() => setPorCancelar(cita)}
                      >
                        Cancelar
                      </Boton>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      {abierta && <DetalleCita cita={abierta} alCerrar={() => setAbierta(undefined)} />}

      {porCancelar && (
        <ConfirmarCancelacion
          inicio={porCancelar.inicio}
          detalle={`de ${nombreCompleto(porCancelar.paciente)}`}
          cancelar={() => cancelar(porCancelar)}
          alCerrar={() => setPorCancelar(undefined)}
        />
      )}
    </>
  );
}
