import { ahoraEnBogota, diaDeSemana, hora, hoyEnBogota, lunesDe, semanaDe, sumarDias } from '../utilidades/fechas';

test('el día es el de Bogotá aunque en UTC ya sea mañana', () => {
  expect(hoyEnBogota(new Date('2026-03-31T03:00:00Z'))).toBe('2026-03-30');
  expect(ahoraEnBogota(new Date('2026-03-31T03:00:00Z'))).toBe('2026-03-30T22:00:00');
});

test('suma días cruzando mes y año', () => {
  expect(sumarDias('2026-12-31', 1)).toBe('2027-01-01');
  expect(sumarDias('2026-03-01', -1)).toBe('2026-02-28');
});

test('la semana empieza el lunes, también para un domingo', () => {
  expect(diaDeSemana('2026-04-05')).toBe(7);
  expect(lunesDe('2026-04-05')).toBe('2026-03-30');
  expect(semanaDe('2026-04-01')).toEqual([
    '2026-03-30', '2026-03-31', '2026-04-01', '2026-04-02', '2026-04-03', '2026-04-04', '2026-04-05',
  ]);
});

test.each([
  ['2026-03-30T08:00:00', '8:00 a. m.'],
  ['2026-03-30T12:20:00', '12:20 p. m.'],
  ['2026-03-30T17:30:00', '5:30 p. m.'],
])('%s se lee %s', (fechaHora, esperado) => expect(hora(fechaHora)).toBe(esperado));
