import { resumirHorarios } from '../utilidades/horarios';

const turnos = (dias: number[], horaInicio = '07:00:00', horaFin = '13:00:00') =>
  dias.map((dia) => ({ dia, horaInicio, horaFin }));

test('resume días seguidos, sueltos y franjas distintas', () => {
  expect(resumirHorarios(turnos([1, 2, 3, 4, 5]))).toEqual(['Lunes a viernes, 7:00 a. m. a 1:00 p. m.']);
  expect(resumirHorarios(turnos([1, 3, 5]))).toEqual(['Lunes, miércoles y viernes, 7:00 a. m. a 1:00 p. m.']);
  expect(resumirHorarios([...turnos([2, 4]), ...turnos([6], '08:00:00', '12:00:00')])).toEqual([
    'Martes y jueves, 7:00 a. m. a 1:00 p. m.',
    'Sábado, 8:00 a. m. a 12:00 p. m.',
  ]);
});
