import type { Cupo, EstadoCupo } from '../api/tipos';
import { hora } from '../utilidades/fechas';

const LEYENDA: Record<EstadoCupo, string> = {
  DISPONIBLE: 'Disponible',
  OCUPADO: 'Ocupada',
  SIN_ANTICIPACION: 'Muy pronto',
};

type Props = { cupos: Cupo[]; elegido?: string; alElegir: (inicio: string) => void };

/** Todas las horas del turno. Las ocupadas se ven, pero no se pueden elegir. */
export function RejillaCupos({ cupos, elegido, alElegir }: Props) {
  return (
    <div className="cupos" role="group" aria-label="Hora">
      {cupos.map(({ inicio, estado }) => (
        <button
          key={inicio}
          type="button"
          className={`cupo cupo-${estado.toLowerCase()}`}
          disabled={estado !== 'DISPONIBLE'}
          aria-pressed={inicio === elegido}
          onClick={() => alElegir(inicio)}
        >
          <b>{hora(inicio)}</b>
          <small>{inicio === elegido ? 'Elegida' : LEYENDA[estado]}</small>
        </button>
      ))}
    </div>
  );
}
