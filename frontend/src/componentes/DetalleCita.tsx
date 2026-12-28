import type { CitaAgenda } from '../api/tipos';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';
import { edadEnAnios, nombreCompleto, nombreGenero } from '../utilidades/paciente';
import { Boton } from './Boton';
import { Dialogo } from './Dialogo';

const SIN_DATO = '—';

/** Todos los datos de quien pidió la cita. Solo los ve su médico. */
export function DetalleCita({ cita, alCerrar }: { cita: CitaAgenda; alCerrar: () => void }) {
  const { paciente } = cita;
  return (
    <Dialogo
      titulo={nombreCompleto(paciente)}
      alCerrar={alCerrar}
      acciones={
        <Boton variante="secundario" onClick={alCerrar}>
          Cerrar
        </Boton>
      }
    >
      <p>
        {mayusculaInicial(fechaLarga(cita.inicio))}, {hora(cita.inicio)}
      </p>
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
