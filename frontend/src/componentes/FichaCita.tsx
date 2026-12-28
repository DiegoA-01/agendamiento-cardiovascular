import type { Cita } from '../api/tipos';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';
import { EstadoCita } from './EstadoCita';

export function FichaCita({ cita }: { cita: Cita }) {
  return (
    <div className="ficha">
      <p className="ficha-hora">
        {hora(cita.inicio)} <EstadoCita estado={cita.estado} />
      </p>
      <p className="ficha-fecha">{mayusculaInicial(fechaLarga(cita.inicio))}</p>
      <dl>
        <dt>Médico</dt>
        <dd>
          {cita.medico}, {cita.especialidad.toLowerCase()}
        </dd>
        <dt>Paciente</dt>
        <dd>{cita.paciente}</dd>
        <dt>Termina</dt>
        <dd>{hora(cita.fin)}</dd>
        <dt>Código</dt>
        <dd className="codigo">{cita.codigo}</dd>
      </dl>
    </div>
  );
}
