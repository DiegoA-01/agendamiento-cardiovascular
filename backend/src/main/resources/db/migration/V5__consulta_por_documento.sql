-- El paciente consulta y cancela con su documento: el código ya no se usa.
ALTER TABLE cita DROP COLUMN codigo;
CREATE INDEX cita_paciente_documento ON cita (paciente_documento, inicio);
