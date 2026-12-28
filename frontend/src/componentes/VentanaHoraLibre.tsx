import { useState } from 'react';
import { ErrorApi } from '../api/cliente';
import type { CitaAgenda } from '../api/tipos';
import { hora } from '../utilidades/fechas';
import { nombreCompleto } from '../utilidades/paciente';
import { Aviso } from './Aviso';
import { Boton } from './Boton';
import { Dialogo } from './Dialogo';

type Props = {
  inicio: string;
  fin: string;
  /** Citas programadas más tarde ese día. */
  posteriores: CitaAgenda[];
  adelantar: (cita: CitaAgenda) => Promise<void>;
  alAgendarOtro: () => void;
  alCerrar: () => void;
};

/** Qué hacer con una hora cancelada: adelantar una cita posterior o agendar a otra persona. */
export function VentanaHoraLibre({ inicio, fin, posteriores, adelantar, alAgendarOtro, alCerrar }: Props) {
  const [elegida, setElegida] = useState<CitaAgenda>();
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);

  async function confirmar(cita: CitaAgenda) {
    setEnviando(true);
    setError(undefined);
    try {
      await adelantar(cita);
    } catch (causa) {
      setError(causa as ErrorApi);
      setEnviando(false);
    }
  }

  return (
    <Dialogo
      titulo="Hora libre"
      detalle={`De ${hora(inicio)} a ${hora(fin)}`}
      alCerrar={alCerrar}
      acciones={
        <>
          <Boton variante="secundario" onClick={alAgendarOtro}>
            Nuevo paciente
          </Boton>
          <Boton disabled={!elegida} ocupado={enviando} onClick={() => elegida && confirmar(elegida)}>
            {enviando ? 'Adelantando…' : 'Adelantar cita'}
          </Boton>
        </>
      }
    >
      {error && <Aviso tipo="error">{error.message}</Aviso>}
      {posteriores.length === 0 ? (
        <p>No hay citas más tarde este día para adelantar. Puede agendar a un nuevo paciente.</p>
      ) : (
        <>
          <p>Elija la cita que quiere adelantar. Acuérdelo antes con el paciente.</p>
          <div className="opciones" role="radiogroup" aria-label="Cita para adelantar">
            {posteriores.map((cita) => (
              <label key={cita.id} className="medico">
                <input
                  type="radio"
                  name="adelantar"
                  checked={cita.id === elegida?.id}
                  onChange={() => setElegida(cita)}
                />
                <b>
                  {hora(cita.inicio)}, {nombreCompleto(cita.paciente)}
                </b>
                <span>Teléfono {cita.paciente.telefono}</span>
              </label>
            ))}
          </div>
        </>
      )}
    </Dialogo>
  );
}
