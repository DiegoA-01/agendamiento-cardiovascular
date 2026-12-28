import type { Cupo } from '../api/tipos';
import { ahoraEnBogota, hora } from '../utilidades/fechas';

type Props = { cupos: Cupo[]; alElegir: (inicio: string) => void };

/** Todas las horas del turno. Las ocupadas se ven, pero no se pueden elegir. */
export function RejillaCupos({ cupos, alElegir }: Props) {
  const ahora = ahoraEnBogota();

  function leyenda({ inicio, estado }: Cupo) {
    if (estado === 'DISPONIBLE') return 'Disponible';
    if (estado === 'OCUPADO') return 'Ocupada';
    return inicio < ahora ? 'Ya pasó' : 'Muy pronto';
  }

  return (
    <div className="cupos" role="group" aria-label="Hora">
      {cupos.map((cupo) => (
        <button
          key={cupo.inicio}
          type="button"
          className={`cupo cupo-${cupo.estado.toLowerCase()}`}
          disabled={cupo.estado !== 'DISPONIBLE'}
          onClick={() => alElegir(cupo.inicio)}
        >
          <b>{hora(cupo.inicio)}</b>
          <small>{leyenda(cupo)}</small>
        </button>
      ))}
    </div>
  );
}
