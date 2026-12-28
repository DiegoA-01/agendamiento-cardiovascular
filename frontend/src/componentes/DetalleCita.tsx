import type { CitaAgenda } from '../api/tipos';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';
import { edadEnAnios, nombreCompleto, nombreGenero } from '../utilidades/paciente';
import { Boton } from './Boton';
import { Dialogo } from './Dialogo';
import { EstadoCita } from './EstadoCita';

const SIN_DATO = '—';

type Props = {
  cita: CitaAgenda;
  alCerrar: () => void;
  alObservar: () => void;
  /** Ausente si la cita ya no se puede cancelar. */
  alCancelar?: () => void;
  /** Ausente si la hora no está libre o faltan menos de 2 horas. */
  alUsarHora?: () => void;
};

/** Todos los datos de quien pidió la cita. Solo los ve su médico. */
export function DetalleCita({ cita, alCerrar, alObservar, alCancelar, alUsarHora }: Props) {
  const { paciente } = cita;
  return (
    <Dialogo
      titulo={nombreCompleto(paciente)}
      detalle={`${mayusculaInicial(fechaLarga(cita.inicio))}, ${hora(cita.inicio)}`}
      alCerrar={alCerrar}
      acciones={
        <>
          {alCancelar && (
            <Boton variante="peligro" onClick={alCancelar}>
              Cancelar cita
            </Boton>
          )}
          <Boton variante="secundario" onClick={alObservar}>
            Observación
          </Boton>
          {alUsarHora && <Boton onClick={alUsarHora}>Usar esta hora</Boton>}
        </>
      }
    >
      <dl className="datos">
        <dt>Estado</dt>
        <dd>
          <EstadoCita estado={cita.estado} />
        </dd>
        <dt>Motivo</dt>
        <dd>{cita.motivo ?? SIN_DATO}</dd>
        <dt>Observación</dt>
        <dd>{cita.observacion ?? SIN_DATO}</dd>
        <dt>Edad</dt>
        <dd>{edadEnAnios(paciente.edad) ?? SIN_DATO}</dd>
        <dt>Género</dt>
        <dd>{nombreGenero(paciente.genero) ?? SIN_DATO}</dd>
        <dt>EPS</dt>
        <dd>{paciente.eps ?? SIN_DATO}</dd>
        <dt>Documento</dt>
        <dd>{paciente.documento}</dd>
        <dt>Teléfono</dt>
        <dd>
          <a href={`tel:${paciente.telefono}`}>{paciente.telefono}</a>
        </dd>
        <dt>Correo</dt>
        <dd>{paciente.correo ? <a href={`mailto:${paciente.correo}`}>{paciente.correo}</a> : SIN_DATO}</dd>
      </dl>
    </Dialogo>
  );
}
