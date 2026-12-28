-- El correo identifica al médico al ingresar: único sin importar mayúsculas.
ALTER TABLE medico DROP CONSTRAINT medico_correo_key;
CREATE UNIQUE INDEX medico_correo_unico ON medico (lower(correo));

ALTER TABLE cita RENAME COLUMN paciente_nombre TO paciente_nombres;
ALTER TABLE cita ADD COLUMN paciente_apellidos varchar(60) NOT NULL DEFAULT '';
ALTER TABLE cita ALTER COLUMN paciente_apellidos DROP DEFAULT;

-- Quedan vacíos solo en las citas anteriores a esta versión. La API los exige.
ALTER TABLE cita
    ADD COLUMN paciente_correo varchar(160),
    ADD COLUMN paciente_edad   integer CHECK (paciente_edad BETWEEN 0 AND 120),
    ADD COLUMN paciente_genero varchar(10) CHECK (paciente_genero IN ('MASCULINO', 'FEMENINO')),
    ADD COLUMN paciente_eps    varchar(100),
    ADD COLUMN motivo          varchar(500);
