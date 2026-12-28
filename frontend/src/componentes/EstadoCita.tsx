import type { EstadoCita as Estado } from '../api/tipos';

const NOMBRES: Record<Estado, string> = {
  PROGRAMADA: 'Programada',
  CANCELADA: 'Cancelada',
  NO_ASISTIO: 'No asistió',
  LLEGO_TARDE: 'Llegó tarde',
};

/** Etiqueta con el estado de la cita. */
export function EstadoCita({ estado }: { estado: Estado }) {
  return <span className={`insignia insignia-${estado.toLowerCase()}`}>{NOMBRES[estado]}</span>;
}
