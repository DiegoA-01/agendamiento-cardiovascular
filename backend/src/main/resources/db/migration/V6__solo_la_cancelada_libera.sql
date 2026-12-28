-- Regla del área: solo una cita cancelada libera la hora. Las demás la ocupan, aunque el paciente no llegue.
ALTER TABLE cita DROP CONSTRAINT cita_sin_cruce;
ALTER TABLE cita ADD CONSTRAINT cita_sin_cruce EXCLUDE USING gist (
    medico_id WITH =,
    tsrange(inicio, fin) WITH &&
) WHERE (estado <> 'CANCELADA');
