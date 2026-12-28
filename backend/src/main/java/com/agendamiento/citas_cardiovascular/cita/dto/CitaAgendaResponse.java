package com.agendamiento.citas_cardiovascular.cita.dto;

import com.agendamiento.citas_cardiovascular.cita.entity.Cita;
import com.agendamiento.citas_cardiovascular.cita.entity.EstadoCita;
import com.agendamiento.citas_cardiovascular.cita.entity.Genero;
import com.agendamiento.citas_cardiovascular.cita.entity.Paciente;
import java.time.LocalDateTime;

/** Lo que ve el médico de una cita de su agenda. El código no se incluye: es la llave del paciente. */
public record CitaAgendaResponse(
        Long id,
        LocalDateTime inicio,
        LocalDateTime fin,
        EstadoCita estado,
        String motivo,
        String observacion,
        DatosPaciente paciente) {

    public record DatosPaciente(
            String documento,
            String nombres,
            String apellidos,
            String telefono,
            String correo,
            Integer edad,
            Genero genero,
            String eps) {
    }

    public static CitaAgendaResponse de(Cita cita) {
        Paciente paciente = cita.getPaciente();
        return new CitaAgendaResponse(
                cita.getId(),
                cita.getInicio(),
                cita.getFin(),
                cita.getEstado(),
                cita.getMotivo(),
                cita.getObservacion(),
                new DatosPaciente(
                        paciente.documento(),
                        paciente.nombres(),
                        paciente.apellidos(),
                        paciente.telefono(),
                        paciente.correo(),
                        paciente.edad(),
                        paciente.genero(),
                        paciente.eps()));
    }
}
