import { cleanup, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { App } from '../App';
import { hoyEnBogota } from '../utilidades/fechas';

type Respuesta = { estado?: number; cuerpo: unknown };
type Rutas = Record<string, Respuesta | (() => Respuesta)>;

const MEDICO = { id: 1, nombre: 'Médico De Prueba', especialidad: 'Medicina general', duracionMinutos: 20 };
const PACIENTE = {
  documento: '10200300', nombres: 'Paciente', apellidos: 'De Prueba', telefono: '3000000000',
  correo: 'paciente@citas.test', edad: 34, genero: 'FEMENINO', eps: 'EPS De Prueba',
};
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

test('agenda y confirma la cita', async () => {
  const pedir = simularApi({
    ...PUBLICAS,
    'POST /api/citas': {
      estado: 201,
      cuerpo: {
        id: 5, medico: MEDICO.nombre, especialidad: MEDICO.especialidad,
        inicio: CUPOS[1]!.inicio, fin: CUPOS[1]!.fin, estado: 'PROGRAMADA',
      },
    },
  });
  const usuario = abrir('/invitado');
  await usuario.click(await screen.findByRole('button', { name: /8:20 a. m./ }));
  await usuario.type(screen.getByLabelText('Nombres'), 'Paciente');
  await usuario.type(screen.getByLabelText('Apellidos'), 'De Prueba');
  await usuario.type(screen.getByLabelText('Documento'), '10200300');
  await usuario.type(screen.getByLabelText('Teléfono'), '3000000000');
  await usuario.type(screen.getByLabelText('Correo'), 'paciente@citas.test');
  await usuario.type(screen.getByLabelText('Edad'), '3a4');
  await usuario.selectOptions(screen.getByLabelText('Género'), 'Femenino');
  await usuario.type(screen.getByLabelText('EPS'), 'EPS De Prueba');
  await usuario.type(screen.getByLabelText('Motivo de consulta'), 'Control de prueba');
  await usuario.click(screen.getByRole('button', { name: 'Agendar cita' }));

  expect(await screen.findByRole('dialog', { name: 'Cita agendada' })).toBeInTheDocument();
  const envio = pedir.mock.calls.find(([, opciones]) => opciones?.method === 'POST');
  expect(JSON.parse(String(envio?.[1]?.body))).toEqual({
    medicoId: 1,
    inicio: CUPOS[1]!.inicio,
    paciente: PACIENTE,
    motivo: 'Control de prueba',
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
  await usuario.click(screen.getByRole('button', { name: 'Elegir otra hora' }));
  await waitFor(() => expect(screen.getByRole('button', { name: /8:20 a. m.\s*Ocupada/ })).toBeDisabled());
});

test('sin sesión no se llega a la agenda del médico', () => {
  simularApi(PUBLICAS);
  abrir('/medico');
  expect(screen.getByRole('heading', { name: 'Agende su cita médica' })).toBeInTheDocument();
});

test('un token rechazado cierra la sesión y avisa', async () => {
  sessionStorage.setItem(
    'agenda.sesion',
    JSON.stringify({ token: 't', expiraEn: new Date(Date.now() + 60_000).toISOString(), medico: MEDICO }),
  );
  simularApi({ ...PUBLICAS, 'GET /api/agenda': { estado: 401, cuerpo: {} } });
  abrir('/medico');

  expect(await screen.findByText('Su sesión venció. Ingrese de nuevo.')).toBeInTheDocument();
  expect(sessionStorage.getItem('agenda.sesion')).toBeNull();
});

test('el médico ve los datos del paciente y cancela una cita tras confirmar', async () => {
  let estado = 'PROGRAMADA';
  const fecha = `${HOY}T23:59:00`;
  sessionStorage.setItem(
    'agenda.sesion',
    JSON.stringify({ token: 't', expiraEn: new Date(Date.now() + 60_000).toISOString(), medico: MEDICO }),
  );
  const cita = () => ({
    id: 7, inicio: fecha, fin: fecha, estado,
    paciente: PACIENTE, motivo: 'Control de prueba', observacion: null,
  });
  simularApi({
    'GET /api/agenda': () => ({ cuerpo: [cita()] }),
    'POST /api/agenda/citas/7/cancelacion': () => {
      estado = 'CANCELADA';
      return { cuerpo: cita() };
    },
  });
  const usuario = abrir('/medico');
  await usuario.click(await screen.findByRole('button', { name: 'Ver los datos de Paciente De Prueba' }));
  const ficha = screen.getByRole('dialog', { name: 'Paciente De Prueba' });
  for (const dato of ['34 años', 'Femenino', 'EPS De Prueba', '10200300', '3000000000', 'paciente@citas.test', 'Control de prueba']) {
    expect(ficha).toHaveTextContent(dato);
  }
  await usuario.click(screen.getByRole('button', { name: 'Cancelar cita' }));
  await usuario.click(screen.getByRole('button', { name: 'Sí, cancelar' }));

  expect(await screen.findByText('Cancelada')).toBeInTheDocument();
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
});

test('al cambiar de hora se conservan los datos escritos', async () => {
  simularApi(PUBLICAS);
  const usuario = abrir('/invitado');
  await usuario.click(await screen.findByRole('button', { name: /8:20 a. m./ }));
  await usuario.type(screen.getByLabelText('Nombres'), 'Paciente');
  await usuario.click(screen.getByRole('button', { name: 'Cerrar ventana' }));
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument();

  await usuario.click(screen.getByRole('button', { name: /8:20 a. m./ }));
  expect(screen.getByLabelText('Nombres')).toHaveValue('Paciente');
});

test('el invitado consulta y cancela con su documento y su teléfono', async () => {
  const cita = {
    id: 5, medico: MEDICO.nombre, especialidad: MEDICO.especialidad,
    inicio: '2099-01-05T08:00:00', fin: '2099-01-05T08:20:00', estado: 'PROGRAMADA',
  };
  const pedir = simularApi({
    'POST /api/citas/consulta': { cuerpo: [cita] },
    'POST /api/citas/5/cancelacion': { cuerpo: { ...cita, estado: 'CANCELADA' } },
  });
  const usuario = abrir('/invitado/mi-cita');
  await usuario.type(screen.getByLabelText('Documento del paciente'), '10200300');
  await usuario.type(screen.getByLabelText('Teléfono'), '3000000000');
  await usuario.click(screen.getByRole('button', { name: 'Buscar citas' }));
  await usuario.click(await screen.findByRole('button', { name: 'Cancelar cita' }));
  await usuario.click(screen.getByRole('button', { name: 'Sí, cancelar' }));

  expect(await screen.findByText('La cita está cancelada y la hora quedó libre.')).toBeInTheDocument();
  expect(screen.queryByRole('button', { name: 'Cancelar cita' })).not.toBeInTheDocument();
  expect(pedir.mock.calls.at(-1)?.[1]?.body).toBe('{"documento":"10200300","telefono":"3000000000"}');
});

describe('panel del médico a las 6:00 a. m.', () => {
  const base = { paciente: PACIENTE, motivo: 'Control', observacion: null as string | null, estado: 'PROGRAMADA' };
  const cita = (id: number, horas: string, otros = {}) => ({
    ...base, id, inicio: `${HOY}T${horas}:00:00`, fin: `${HOY}T${horas}:20:00`, ...otros,
  });

  beforeEach(() => {
    // Solo se fija la fecha: los temporizadores siguen siendo reales.
    vi.useFakeTimers({ toFake: ['Date'], now: new Date(`${HOY}T06:00:00-05:00`) });
    sessionStorage.setItem(
      'agenda.sesion',
      JSON.stringify({ token: 't', expiraEn: new Date(Date.now() + 60_000).toISOString(), medico: MEDICO }),
    );
  });
  afterEach(() => void vi.useRealTimers());

  test('si el paciente no llega lo anota, y la hora no se ofrece de nuevo', async () => {
    const ausente = cita(1, '05');
    const pedir = simularApi({
      'GET /api/agenda': () => ({ cuerpo: [ausente] }),
      'POST /api/agenda/citas/1/observacion': () => {
        Object.assign(ausente, { estado: 'NO_ASISTIO', observacion: 'No contestó' });
        return { cuerpo: ausente };
      },
    });
    const usuario = abrir('/medico');
    await usuario.click(await screen.findByRole('button', { name: /^Ver los datos/ }));
    await usuario.click(screen.getByRole('button', { name: 'Observación' }));
    await usuario.selectOptions(screen.getByLabelText('¿Qué pasó con la cita?'), 'No se presentó');
    await usuario.type(screen.getByLabelText('Observación'), 'No contestó');
    await usuario.click(screen.getByRole('button', { name: 'Guardar' }));

    expect(await screen.findByText('Observación: No contestó')).toBeInTheDocument();
    expect(screen.getByText('No asistió')).toBeInTheDocument();
    const envio = pedir.mock.calls.find(([ruta]) => ruta.endsWith('/observacion'));
    expect(JSON.parse(String(envio?.[1]?.body))).toEqual({ novedad: 'NO_ASISTIO', observacion: 'No contestó' });
    await usuario.click(screen.getByRole('button', { name: /^Ver los datos/ }));
    expect(screen.queryByRole('button', { name: 'Usar esta hora' })).not.toBeInTheDocument();
  });

  test('adelanta una cita a una hora cancelada con 2 horas de anticipación', async () => {
    const posterior = cita(2, '10', { paciente: { ...PACIENTE, nombres: 'Otra', apellidos: 'Persona' } });
    const pedir = simularApi({
      'GET /api/agenda': () => ({ cuerpo: [cita(1, '08', { estado: 'CANCELADA' }), posterior] }),
      'POST /api/agenda/citas/2/adelanto': () => ({ cuerpo: Object.assign(posterior, { inicio: `${HOY}T08:00:00` }) }),
    });
    const usuario = abrir('/medico');
    await usuario.click(await screen.findByRole('button', { name: 'Ver los datos de Paciente De Prueba' }));
    await usuario.click(screen.getByRole('button', { name: 'Usar esta hora' }));
    await usuario.click(screen.getByRole('radio', { name: /Otra Persona/ }));
    await usuario.click(screen.getByRole('button', { name: 'Adelantar cita' }));

    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
    const envio = pedir.mock.calls.find(([ruta]) => ruta.endsWith('/adelanto'));
    expect(JSON.parse(String(envio?.[1]?.body))).toEqual({ inicio: `${HOY}T08:00:00` });
  });

  test('con menos de 2 horas no ofrece la hora cancelada', async () => {
    simularApi({ 'GET /api/agenda': { cuerpo: [cita(1, '07', { estado: 'CANCELADA' })] } });
    const usuario = abrir('/medico');
    await usuario.click(await screen.findByRole('button', { name: /^Ver los datos/ }));
    expect(screen.queryByRole('button', { name: 'Usar esta hora' })).not.toBeInTheDocument();
  });
});
