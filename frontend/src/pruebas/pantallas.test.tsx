import { cleanup, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { App } from '../App';
import { hoyEnBogota } from '../utilidades/fechas';

type Respuesta = { estado?: number; cuerpo: unknown };
type Rutas = Record<string, Respuesta | (() => Respuesta)>;

const MEDICO = { id: 1, nombre: 'Médico De Prueba', especialidad: 'Medicina general', duracionMinutos: 20 };
const HOY = hoyEnBogota();
const CUPOS = [
  { inicio: `${HOY}T08:00:00`, fin: `${HOY}T08:20:00`, estado: 'OCUPADO' },
  { inicio: `${HOY}T08:20:00`, fin: `${HOY}T08:40:00`, estado: 'DISPONIBLE' },
];
const PUBLICAS: Rutas = {
  'GET /api/medicos': { cuerpo: [MEDICO] },
  'GET /api/medicos/1/horarios': {
    cuerpo: [1, 2, 3, 4, 5, 6, 7].map((dia) => ({ dia, horaInicio: '08:00:00', horaFin: '09:00:00' })),
  },
  'GET /api/medicos/1/disponibilidad': { cuerpo: CUPOS },
};

function simularApi(rutas: Rutas) {
  const pedir = vi.fn(async (ruta: string, opciones?: RequestInit) => {
    const encontrada = rutas[`${opciones?.method ?? 'GET'} ${ruta.split('?')[0]}`];
    if (!encontrada) throw new Error(`Ruta sin simular: ${ruta}`);
    const { estado = 200, cuerpo } = typeof encontrada === 'function' ? encontrada() : encontrada;
    return new Response(JSON.stringify(cuerpo), { status: estado });
  });
  vi.stubGlobal('fetch', pedir);
  return pedir;
}

function abrir(ruta: string) {
  window.history.pushState({}, '', ruta);
  render(<App />);
  return userEvent.setup();
}

afterEach(() => {
  cleanup();
  sessionStorage.clear();
  vi.unstubAllGlobals();
});

test('el invitado entra sin iniciar sesión y ve las horas ocupadas bloqueadas', async () => {
  simularApi(PUBLICAS);
  const usuario = abrir('/');
  await usuario.click(screen.getByRole('button', { name: 'Entrar como invitado' }));

  expect(await screen.findByRole('button', { name: /8:00 a. m.\s*Ocupada/ })).toBeDisabled();
  expect(screen.getByRole('button', { name: /8:20 a. m.\s*Disponible/ })).toBeEnabled();
});

test('agenda y muestra el código', async () => {
  const pedir = simularApi({
    ...PUBLICAS,
    'POST /api/citas': {
      estado: 201,
      cuerpo: {
        codigo: 'ABCDEFGHJK', medico: MEDICO.nombre, especialidad: MEDICO.especialidad,
        inicio: CUPOS[1]!.inicio, fin: CUPOS[1]!.fin, estado: 'PROGRAMADA', paciente: 'Paciente De Prueba',
      },
    },
  });
  const usuario = abrir('/invitado');
  await usuario.click(await screen.findByRole('button', { name: /8:20 a. m./ }));
  await usuario.type(screen.getByLabelText('Documento'), '10200300');
  await usuario.type(screen.getByLabelText('Nombre completo'), 'Paciente De Prueba');
  await usuario.type(screen.getByLabelText('Teléfono'), '3000000000');
  await usuario.click(screen.getByRole('button', { name: 'Agendar cita' }));

  expect(await screen.findByText('ABCDEFGHJK')).toBeInTheDocument();
  const envio = pedir.mock.calls.find(([, opciones]) => opciones?.method === 'POST');
  expect(JSON.parse(String(envio?.[1]?.body))).toEqual({
    medicoId: 1,
    inicio: CUPOS[1]!.inicio,
    paciente: { documento: '10200300', nombre: 'Paciente De Prueba', telefono: '3000000000' },
  });
});

test('si otra persona gana la hora, explica el motivo y la muestra ocupada', async () => {
  let tomada = false;
  simularApi({
    ...PUBLICAS,
    'GET /api/medicos/1/disponibilidad': () => ({
      cuerpo: CUPOS.map((cupo) => (tomada ? { ...cupo, estado: 'OCUPADO' } : cupo)),
    }),
    'POST /api/citas': () => {
      tomada = true;
      return { estado: 409, cuerpo: { codigo: 'HORA_OCUPADA', detail: 'Esa hora ya está ocupada. Elija otra.' } };
    },
  });
  const usuario = abrir('/invitado');
  await usuario.click(await screen.findByRole('button', { name: /8:20 a. m./ }));
  await usuario.click(screen.getByRole('button', { name: 'Agendar cita' }));

  expect(await screen.findByRole('alert')).toHaveTextContent('Esa hora ya está ocupada');
  await waitFor(() => expect(screen.getByRole('button', { name: /8:20 a. m.\s*Ocupada/ })).toBeDisabled());
});

test('sin sesión no se llega a la agenda del médico', () => {
  simularApi({});
  abrir('/medico');
  expect(screen.getByRole('heading', { name: 'Ingreso para médicos' })).toBeInTheDocument();
});

test('un token rechazado cierra la sesión y avisa', async () => {
  sessionStorage.setItem(
    'agenda.sesion',
    JSON.stringify({ token: 't', expiraEn: new Date(Date.now() + 60_000).toISOString(), medico: MEDICO }),
  );
  simularApi({ 'GET /api/agenda': { estado: 401, cuerpo: {} } });
  abrir('/medico');

  expect(await screen.findByText('Su sesión venció. Ingrese de nuevo.')).toBeInTheDocument();
  expect(sessionStorage.getItem('agenda.sesion')).toBeNull();
});

test('el médico cancela una cita tras confirmar', async () => {
  let estado = 'PROGRAMADA';
  const fecha = `${HOY}T23:59:00`;
  sessionStorage.setItem(
    'agenda.sesion',
    JSON.stringify({ token: 't', expiraEn: new Date(Date.now() + 60_000).toISOString(), medico: MEDICO }),
  );
  const cita = () => ({
    id: 7, inicio: fecha, fin: fecha, estado,
    documento: '10200300', nombre: 'Paciente De Prueba', telefono: '3000000000',
  });
  simularApi({
    'GET /api/agenda': () => ({ cuerpo: [cita()] }),
    'POST /api/agenda/citas/7/cancelacion': () => {
      estado = 'CANCELADA';
      return { cuerpo: cita() };
    },
  });
  const usuario = abrir('/medico');
  await usuario.click(await screen.findByRole('button', { name: 'Cancelar la cita de Paciente De Prueba' }));
  await usuario.click(screen.getByRole('button', { name: 'Cancelar la cita' }));

  expect(await screen.findByText('Cancelada')).toBeInTheDocument();
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
});
