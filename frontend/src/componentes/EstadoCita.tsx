import type { EstadoCita as Estado } from '../api/tipos';

export function EstadoCita({ estado }: { estado: Estado }) {
  return (
    <span className={`insignia insignia-${estado.toLowerCase()}`}>
      {estado === 'PROGRAMADA' ? 'Programada' : 'Cancelada'}
    </span>
  );
}
