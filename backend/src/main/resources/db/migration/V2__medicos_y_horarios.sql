INSERT INTO medico (nombre, especialidad, correo) VALUES
    ('Hernán Villamizar', 'MEDICINA_GENERAL', 'hernan.villamizar@citas.test'),
    ('Yolima Castellanos', 'MEDICINA_GENERAL', 'yolima.castellanos@citas.test'),
    ('Óscar Pinzón', 'CARDIOLOGIA', 'oscar.pinzon@citas.test'),
    ('Marcela Afanador', 'CARDIOLOGIA', 'marcela.afanador@citas.test');

INSERT INTO horario (medico_id, dia, hora_inicio, hora_fin)
SELECT m.id, t.dia, t.inicio::time, t.fin::time
FROM medico m
JOIN (VALUES
    ('hernan.villamizar@citas.test', 'MONDAY', '07:00', '13:00'),
    ('hernan.villamizar@citas.test', 'TUESDAY', '07:00', '13:00'),
    ('hernan.villamizar@citas.test', 'WEDNESDAY', '07:00', '13:00'),
    ('hernan.villamizar@citas.test', 'THURSDAY', '07:00', '13:00'),
    ('hernan.villamizar@citas.test', 'FRIDAY', '07:00', '13:00'),
    ('yolima.castellanos@citas.test', 'MONDAY', '13:00', '19:00'),
    ('yolima.castellanos@citas.test', 'TUESDAY', '13:00', '19:00'),
    ('yolima.castellanos@citas.test', 'WEDNESDAY', '13:00', '19:00'),
    ('yolima.castellanos@citas.test', 'THURSDAY', '13:00', '19:00'),
    ('yolima.castellanos@citas.test', 'FRIDAY', '13:00', '19:00'),
    ('oscar.pinzon@citas.test', 'MONDAY', '08:00', '12:00'),
    ('oscar.pinzon@citas.test', 'WEDNESDAY', '08:00', '12:00'),
    ('oscar.pinzon@citas.test', 'FRIDAY', '08:00', '12:00'),
    ('marcela.afanador@citas.test', 'TUESDAY', '14:00', '18:00'),
    ('marcela.afanador@citas.test', 'THURSDAY', '14:00', '18:00')
) AS t (correo, dia, inicio, fin) ON t.correo = m.correo;
