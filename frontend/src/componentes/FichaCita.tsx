import type { Cita } from '../api/tipos';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';
import { EstadoCita } from './EstadoCita';

/** Resumen de la cita que ve el invitado, con su código. */
export function FichaCita({ cita }: { cita: Cita }) {
  return (
    <dl className="datos">
      <dt>Código</dt>
      <dd className="codigo">{cita.codigo}</dd>
      <dt>Día</dt>
      <dd>{mayusculaInicial(fechaLarga(cita.inicio))}</dd>
      <dt>Hora</dt>
      <dd>
        {hora(cita.inicio)} a {hora(cita.fin)}
      </dd>
      <dt>Médico</dt>
      <dd>
        {cita.medico}, {cita.especialidad.toLowerCase()}
      </dd>
      <dt>Paciente</dt>
      <dd>{cita.paciente}</dd>
      <dt>Estado</dt>
      <dd>
        <EstadoCita estado={cita.estado} />
      </dd>
    </dl>
  );
}
