import type { CitaAgenda } from '../api/tipos';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';
import { edadEnAnios, nombreCompleto, nombreGenero } from '../utilidades/paciente';
import { Boton } from './Boton';
import { Dialogo } from './Dialogo';

const SIN_DATO = '—';

type Props = {
  cita: CitaAgenda;
  alCerrar: () => void;
  /** Ausente si la cita ya no se puede cancelar. */
  alCancelar?: () => void;
};

/** Todos los datos de quien pidió la cita. Solo los ve su médico. */
export function DetalleCita({ cita, alCerrar, alCancelar }: Props) {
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
          <Boton variante="secundario" onClick={alCerrar}>
            Cerrar
          </Boton>
        </>
      }
    >
      <dl className="datos">
        <dt>Motivo</dt>
        <dd>{cita.motivo ?? SIN_DATO}</dd>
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
