import type { Medico } from '../api/tipos';

type Props = { medicos: Medico[]; elegido?: number; alElegir: (id: number) => void };

export function ListaMedicos({ medicos, elegido, alElegir }: Props) {
  return (
    <div className="medicos" role="radiogroup" aria-label="Médico">
      {medicos.map((medico) => (
        <label key={medico.id} className="medico">
          <input type="radio" name="medico" checked={medico.id === elegido} onChange={() => alElegir(medico.id)} />
          <b>{medico.nombre}</b>
          <span>{medico.especialidad}</span>
          <span>{medico.duracionMinutos} minutos</span>
        </label>
      ))}
    </div>
  );
}
