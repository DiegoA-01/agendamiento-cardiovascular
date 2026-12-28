import type { Medico } from '../api/tipos';

type Props = { medicos: Medico[]; elegido?: number; alElegir: (id: number) => void };

export function ListaMedicos({ medicos, elegido, alElegir }: Props) {
  const especialidades = [...new Set(medicos.map((medico) => medico.especialidad))];
  return (
    <div className="medicos">
      {especialidades.map((especialidad) => {
        const grupo = medicos.filter((medico) => medico.especialidad === especialidad);
        return (
          <fieldset key={especialidad}>
            <legend>
              {especialidad} <span>{grupo[0]?.duracionMinutos} min por cita</span>
            </legend>
            {grupo.map((medico) => (
              <label key={medico.id} className="medico">
                <input
                  type="radio"
                  name="medico"
                  checked={medico.id === elegido}
                  onChange={() => alElegir(medico.id)}
                />
                {medico.nombre}
              </label>
            ))}
          </fieldset>
        );
      })}
    </div>
  );
}
