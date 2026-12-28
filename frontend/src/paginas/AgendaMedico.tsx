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
import { FORMULARIO_VACIO } from '../componentes/FormularioPaciente';
import { Marco } from '../componentes/Marco';
import { SelectorSemana } from '../componentes/SelectorSemana';
import { VentanaAgendar } from '../componentes/VentanaAgendar';
import { VentanaHoraLibre } from '../componentes/VentanaHoraLibre';
import { VentanaObservacion } from '../componentes/VentanaObservacion';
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

/** Una sola ventana abierta a la vez, siempre sobre una cita. */
type Ventana = { tipo: 'detalle' | 'observar' | 'hora-libre' | 'atender' | 'cancelar'; cita: CitaAgenda };

const contarCitas = (cantidad: number) => `${cantidad} ${cantidad === 1 ? 'cita' : 'citas'}`;

/** Panel del médico. Sin sesión vuelve al inicio. */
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

/**
 * Agenda semanal con las citas del día elegido. Trae la semana completa de una vez, para cambiar de día sin
 * esperar. Si la API responde 401, el token venció y se cierra la sesión.
 */
function Agenda({ sesion }: { sesion: Sesion }) {
  const { vencer } = useSesion();
  const hoy = hoyEnBogota();
  const [fecha, setFecha] = useState(hoy);
  const [ventana, setVentana] = useState<Ventana>();
  const [datos, setDatos] = useState(FORMULARIO_VACIO);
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
  // Las que dejaron la hora libre van al final: el médico necesita ver primero a quién atiende.
  const delDia = (semana.datos ?? [])
    .filter((cita) => cita.inicio.startsWith(fecha))
    .sort((a, b) => Number(a.estado !== 'PROGRAMADA') - Number(b.estado !== 'PROGRAMADA'));
  const totalSemana = semana.datos?.filter((cita) => cita.estado === 'PROGRAMADA').length ?? 0;
  const ahora = ahoraEnBogota();
  const proxima = delDia.find((cita) => cita.estado === 'PROGRAMADA' && cita.fin > ahora);

  /** La cita dejó su hora libre, no ha terminado y nadie más la tomó. */
  const horaLibre = (cita: CitaAgenda) =>
    cita.estado !== 'PROGRAMADA' &&
    cita.fin > ahora &&
    !delDia.some((otra) => otra.estado === 'PROGRAMADA' && otra.inicio < cita.fin && otra.fin > cita.inicio);

  const posteriores = (cita: CitaAgenda) =>
    delDia.filter((otra) => otra.estado === 'PROGRAMADA' && otra.inicio > cita.inicio && otra.inicio > ahora);

  /** Ejecuta un cambio en la agenda. Si el token venció, cierra la sesión. */
  async function cambiar<T>(accion: Promise<T>): Promise<T> {
    try {
      const resultado = await accion;
      await semana.recargar();
      return resultado;
    } catch (causa) {
      if ((causa as ErrorApi).estado === 401) vencer();
      throw causa;
    }
  }

  const abrir = (tipo: Ventana['tipo'], cita: CitaAgenda) => setVentana({ tipo, cita });
  const cerrar = () => setVentana(undefined);

  return (
    <>
      <div className="titulo">
        <div>
          <h1>Mi agenda</h1>
          <p>
            {semana.datos
              ? `${contarCitas(programadas(fecha))} ${fecha === hoy ? 'hoy' : 'este día'}, ${contarCitas(totalSemana)} en la semana`
              : `${sesion.medico.especialidad}, citas de ${sesion.medico.duracionMinutos} minutos`}
          </p>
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

      <section className="hoja" aria-label="Agenda de la semana">
        <SelectorSemana
          fecha={fecha}
          hoy={hoy}
          alCambiar={setFecha}
          permitePasado
          detalle={(dia) =>
            semana.datos ? (
              <>
                {programadas(dia)}
                <i className="dia-unidad">{programadas(dia) === 1 ? ' cita' : ' citas'}</i>
              </>
            ) : (
              '…'
            )
          }
        />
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
                    <b>{hora(cita.inicio)}</b>{' '}
                    <small>a {hora(cita.fin)}</small>
                  </td>
                  <td data-campo="paciente">
                    <b>{nombreCompleto(cita.paciente)}</b>
                    <small>{resumenPaciente(cita.paciente)}</small>
                  </td>
                  <td data-campo="motivo">
                    <span>{cita.motivo ?? '—'}</span>
                    {cita.observacion && <small>Observación: {cita.observacion}</small>}
                  </td>
                  <td data-campo="estado">
                    <EstadoCita estado={cita.estado} />
                  </td>
                  <td data-campo="accion">
                    <Boton
                      variante="secundario"
                      aria-label={`Ver los datos de ${nombreCompleto(cita.paciente)}`}
                      onClick={() => abrir('detalle', cita)}
                    >
                      Ver datos
                    </Boton>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      {ventana?.tipo === 'detalle' && (
        <DetalleCita
          cita={ventana.cita}
          alCerrar={cerrar}
          alObservar={() => abrir('observar', ventana.cita)}
          alCancelar={
            ventana.cita.estado === 'PROGRAMADA' && ventana.cita.inicio > ahora
              ? () => abrir('cancelar', ventana.cita)
              : undefined
          }
          alUsarHora={horaLibre(ventana.cita) ? () => abrir('hora-libre', ventana.cita) : undefined}
        />
      )}

      {ventana?.tipo === 'observar' && (
        <VentanaObservacion
          cita={ventana.cita}
          puedeInformarNovedad={ventana.cita.estado === 'PROGRAMADA' && ventana.cita.inicio <= ahora}
          guardar={async (novedad, observacion) => {
            const cita = await cambiar(api.observar(sesion.token, ventana.cita.id, novedad, observacion));
            // Recién liberada y sin terminar: se ofrece usarla de una vez.
            if (novedad && cita.fin > ahoraEnBogota()) abrir('hora-libre', cita);
            else cerrar();
          }}
          alCerrar={cerrar}
        />
      )}

      {ventana?.tipo === 'hora-libre' && (
        <VentanaHoraLibre
          inicio={ventana.cita.inicio}
          fin={ventana.cita.fin}
          posteriores={posteriores(ventana.cita)}
          adelantar={async (cita) => {
            await cambiar(api.adelantar(sesion.token, cita.id, ventana.cita.inicio));
            cerrar();
          }}
          alAtenderOtro={() => abrir('atender', ventana.cita)}
          alCerrar={cerrar}
        />
      )}

      {ventana?.tipo === 'atender' && (
        <VentanaAgendar
          medico={sesion.medico}
          inicio={ventana.cita.inicio}
          disponible={horaLibre(ventana.cita)}
          agendar={({ inicio, paciente, motivo }) => cambiar(api.atender(sesion.token, { inicio, paciente, motivo }))}
          volver="Volver"
          datos={datos}
          alCambiarDatos={setDatos}
          alTerminar={semana.recargar}
          alAgendar={() => setDatos(FORMULARIO_VACIO)}
          alCerrar={cerrar}
        />
      )}

      {ventana?.tipo === 'cancelar' && (
        <ConfirmarCancelacion
          inicio={ventana.cita.inicio}
          detalle={`de ${nombreCompleto(ventana.cita.paciente)}`}
          cancelar={async () => {
            await cambiar(api.cancelarDeAgenda(sesion.token, ventana.cita.id));
          }}
          alCerrar={cerrar}
        />
      )}
    </>
  );
}
