import type { Horario } from '../api/tipos';
import { hora, mayusculaInicial } from './fechas';

const DIAS = ['lunes', 'martes', 'miércoles', 'jueves', 'viernes', 'sábado', 'domingo'];
const lista = new Intl.ListFormat('es', { type: 'conjunction' });

function nombrarDias(dias: number[]): string {
  const nombres = dias.map((dia) => DIAS[dia - 1]!);
  const seguidos = dias.every((dia, i) => i === 0 || dia === dias[i - 1]! + 1);
  return seguidos && dias.length > 2 ? `${nombres[0]} a ${nombres.at(-1)}` : lista.format(nombres);
}

/** "Lunes a viernes, 7:00 a. m. a 1:00 p. m.". Una línea por cada franja distinta. */
export function resumirHorarios(horarios: Horario[]): string[] {
  const franjas = Map.groupBy(horarios, ({ horaInicio, horaFin }) => `${horaInicio}/${horaFin}`);
  return [...franjas.values()].map((turnos) => {
    const { horaInicio, horaFin } = turnos[0]!;
    const dias = turnos.map(({ dia }) => dia).sort((a, b) => a - b);
    return mayusculaInicial(`${nombrarDias(dias)}, ${hora(`2000-01-01T${horaInicio}`)} a ${hora(`2000-01-01T${horaFin}`)}`);
  });
}
