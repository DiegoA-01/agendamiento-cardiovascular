ALTER TABLE cita ADD COLUMN observacion varchar(500);

-- Si el paciente no llegó, o llegó tarde y no se atendió, la hora se puede usar de nuevo.
-- Desde ahora solo una cita programada ocupa el horario.
ALTER TABLE cita DROP CONSTRAINT cita_sin_cruce;
ALTER TABLE cita ADD CONSTRAINT cita_sin_cruce EXCLUDE USING gist (
    medico_id WITH =,
    tsrange(inicio, fin) WITH &&
) WHERE (estado = 'PROGRAMADA');
