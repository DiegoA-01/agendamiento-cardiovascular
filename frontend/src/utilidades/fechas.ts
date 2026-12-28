/**
 * Las fechas se manejan como texto "AAAA-MM-DD" en hora de Bogotá.
 * Los cálculos usan UTC para que la zona del navegador nunca corra un día.
 */
const ZONA = 'America/Bogota';

const aUtc = (fecha: string) => new Date(`${fecha.slice(0, 10)}T00:00:00Z`);
const aTexto = (fecha: Date) => fecha.toISOString().slice(0, 10);

/** "2026-03-30T08:15:00" en Bogotá, comparable con las fechas de la API. */
export function ahoraEnBogota(instante = new Date()): string {
  return instante.toLocaleString('sv-SE', { timeZone: ZONA }).replace(' ', 'T');
}

/** Primera hora que se puede agendar: 2 horas después de ahora. La regla la decide la API. */
export const primeraHoraAgendable = () => ahoraEnBogota(new Date(Date.now() + 2 * 60 * 60 * 1000));

export const hoyEnBogota = (instante?: Date) => ahoraEnBogota(instante).slice(0, 10);

export function sumarDias(fecha: string, dias: number): string {
  const resultado = aUtc(fecha);
  resultado.setUTCDate(resultado.getUTCDate() + dias);
  return aTexto(resultado);
}

/** 1 es lunes, 7 es domingo. */
export const diaDeSemana = (fecha: string) => aUtc(fecha).getUTCDay() || 7;

export const lunesDe = (fecha: string) => sumarDias(fecha, 1 - diaDeSemana(fecha));

export const semanaDe = (fecha: string) =>
  Array.from({ length: 7 }, (_, i) => sumarDias(lunesDe(fecha), i));

const formato = (opciones: Intl.DateTimeFormatOptions) =>
  new Intl.DateTimeFormat('es-CO', { timeZone: 'UTC', ...opciones });

const largo = formato({ weekday: 'long', day: 'numeric', month: 'long' });
const mesYAnio = formato({ month: 'long', year: 'numeric' });
const diaCorto = formato({ weekday: 'short' });

export const fechaLarga = (fecha: string) => largo.format(aUtc(fecha));
export const nombreMes = (fecha: string) => mesYAnio.format(aUtc(fecha));
export const nombreDiaCorto = (fecha: string) => diaCorto.format(aUtc(fecha)).replace('.', '');
export const numeroDia = (fecha: string) => Number(fecha.slice(8, 10));

/** Hora de 12 horas: "8:00 a. m.". */
export function hora(fechaHora: string): string {
  const [horas = 0, minutos = 0] = fechaHora.slice(11, 16).split(':').map(Number);
  return `${horas % 12 || 12}:${String(minutos).padStart(2, '0')} ${horas < 12 ? 'a. m.' : 'p. m.'}`;
}

export const mayusculaInicial = (texto: string) => texto.charAt(0).toUpperCase() + texto.slice(1);
