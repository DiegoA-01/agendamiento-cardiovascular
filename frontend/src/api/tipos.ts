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

export type EstadoCita = 'PROGRAMADA' | 'CANCELADA';

export type Cita = {
  codigo: string;
  medico: string;
  especialidad: string;
  inicio: string;
  fin: string;
  estado: EstadoCita;
  paciente: string;
};

export type CitaAgenda = {
  id: number;
  inicio: string;
  fin: string;
  estado: EstadoCita;
  documento: string;
  nombre: string;
  telefono: string;
};

export type Paciente = { documento: string; nombre: string; telefono: string };

export type Identificacion = { documento: string; codigo: string };

export type Sesion = { token: string; expiraEn: string; medico: Medico };
