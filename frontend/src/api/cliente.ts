import type {
  Cita,
  CitaAgenda,
  Cupo,
  Horario,
  Identificacion,
  Medico,
  Novedad,
  NuevaCita,
  Sesion,
} from './tipos';

/**
 * Error de la API ya listo para mostrar.
 * `message` es el texto para la persona, `codigo` identifica la regla y `errores` trae un mensaje por campo.
 * El estado 0 significa que no hubo conexión.
 */
export class ErrorApi extends Error {
  constructor(
    readonly estado: number,
    readonly codigo: string,
    mensaje: string,
    readonly errores: Record<string, string> = {},
  ) {
    super(mensaje);
  }
}

const SIN_CONEXION = 'No pudimos conectar con la agenda. Revise su conexión e intente de nuevo.';

type Opciones = { cuerpo?: unknown; token?: string; metodo?: 'GET' | 'POST' };

/** Única función que llama a la red. Convierte cualquier falla en un `ErrorApi`. */
async function pedir<T>(ruta: string, { cuerpo, token, metodo = 'GET' }: Opciones = {}): Promise<T> {
  const cabeceras: Record<string, string> = {};
  if (cuerpo !== undefined) cabeceras['Content-Type'] = 'application/json';
  if (token) cabeceras.Authorization = `Bearer ${token}`;

  let respuesta: Response;
  try {
    respuesta = await fetch(`/api${ruta}`, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
    });
  } catch {
    throw new ErrorApi(0, 'SIN_CONEXION', SIN_CONEXION);
  }

  if (!respuesta.ok) {
    const problema = await respuesta.json().catch(() => ({}));
    throw new ErrorApi(
      respuesta.status,
      problema.codigo ?? 'ERROR',
      problema.codigo ? problema.detail : SIN_CONEXION,
      problema.errores,
    );
  }
  return respuesta.json();
}

/** Operaciones del backend. Las pantallas usan esto y nunca `fetch` directamente. */
export const api = {
  medicos: () => pedir<Medico[]>('/medicos'),
  horarios: (medicoId: number) => pedir<Horario[]>(`/medicos/${medicoId}/horarios`),
  disponibilidad: (medicoId: number, fecha: string) =>
    pedir<Cupo[]>(`/medicos/${medicoId}/disponibilidad?fecha=${fecha}`),
  programar: (cita: NuevaCita) => pedir<Cita>('/citas', { metodo: 'POST', cuerpo: cita }),
  consultar: (datos: Identificacion) => pedir<Cita[]>('/citas/consulta', { metodo: 'POST', cuerpo: datos }),
  cancelar: (id: number, datos: Identificacion) =>
    pedir<Cita>(`/citas/${id}/cancelacion`, { metodo: 'POST', cuerpo: datos }),
  ingresar: (correo: string, clave: string) =>
    pedir<Sesion>('/auth/login', { metodo: 'POST', cuerpo: { correo, clave } }),
  agenda: (token: string, desde: string, hasta: string) =>
    pedir<CitaAgenda[]>(`/agenda?desde=${desde}&hasta=${hasta}`, { token }),
  cancelarDeAgenda: (token: string, id: number) =>
    pedir<CitaAgenda>(`/agenda/citas/${id}/cancelacion`, { metodo: 'POST', token }),
  observar: (token: string, id: number, novedad: Novedad | null, observacion: string) =>
    pedir<CitaAgenda>(`/agenda/citas/${id}/observacion`, { metodo: 'POST', token, cuerpo: { novedad, observacion } }),
  adelantar: (token: string, id: number, inicio: string) =>
    pedir<CitaAgenda>(`/agenda/citas/${id}/adelanto`, { metodo: 'POST', token, cuerpo: { inicio } }),
  programarEnAgenda: (token: string, cita: Omit<NuevaCita, 'medicoId'>) =>
    pedir<Cita>('/agenda/citas', { metodo: 'POST', token, cuerpo: cita }),
};
