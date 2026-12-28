export type Medico = {
  id: number;
  nombre: string;
  especialidad: string;
  duracionMinutos: number;
};

/** dia: 1 es lunes, 7 es domingo. */
export type Horario = { dia: number; horaInicio: string; horaFin: string };

export type EstadoCupo = 'DISPONIBLE' | 'OCUPADO' | 'SIN_ANTICIPACION';

/** Las fechas llegan en hora de Bogotá y sin zona: "2026-03-30T08:00:00". */
export type Cupo = { inicio: string; fin: string; estado: EstadoCupo };

export type EstadoCita = 'PROGRAMADA' | 'CANCELADA' | Novedad;

/** Por qué no se atendió una cita. */
export type Novedad = 'NO_ASISTIO' | 'LLEGO_TARDE';

export type Cita = {
  id: number;
  medico: string;
  especialidad: string;
  inicio: string;
  fin: string;
  estado: EstadoCita;
};

export type CitaAgenda = {
  id: number;
  inicio: string;
  fin: string;
  estado: EstadoCita;
  motivo: string | null;
  observacion: string | null;
  paciente: PacienteAgenda;
};

export type Genero = 'MASCULINO' | 'FEMENINO';

export type Paciente = {
  documento: string;
  nombres: string;
  apellidos: string;
  telefono: string;
  correo: string;
  edad: number | null;
  genero: Genero | null;
  eps: string;
};

/** Las citas anteriores a estos campos los traen vacíos. */
export type PacienteAgenda = Omit<Paciente, 'correo' | 'eps'> & { correo: string | null; eps: string | null };

export type NuevaCita = { medicoId: number; inicio: string; paciente: Paciente; motivo: string };

/** Con qué consulta o cancela un invitado. */
export type Identificacion = Pick<Paciente, 'documento' | 'telefono'>;

export type Sesion = { token: string; expiraEn: string; medico: Medico };
