import type { Genero, PacienteAgenda } from '../api/tipos';

const GENEROS: Record<Genero, string> = { FEMENINO: 'Femenino', MASCULINO: 'Masculino' };

export const nombreCompleto = ({ nombres, apellidos }: PacienteAgenda) => `${nombres} ${apellidos}`.trim();

export const nombreGenero = (genero: Genero | null) => (genero ? GENEROS[genero] : null);

export const edadEnAnios = (edad: number | null) => (edad === null ? null : `${edad} ${edad === 1 ? 'año' : 'años'}`);

/** "34 años, femenino, EPS Sura". */
export const resumenPaciente = ({ edad, genero, eps }: PacienteAgenda) =>
  [edadEnAnios(edad), nombreGenero(genero)?.toLowerCase(), eps].filter(Boolean).join(', ');
