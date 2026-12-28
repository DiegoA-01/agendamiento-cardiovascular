import { useState } from 'react';
import { ErrorApi } from '../api/cliente';
import { fechaLarga, hora } from '../utilidades/fechas';
import { Aviso } from './Aviso';
import { Boton } from './Boton';
import { Dialogo } from './Dialogo';

type Props = { inicio: string; detalle: string; cancelar: () => Promise<void>; alCerrar: () => void };

export function ConfirmarCancelacion({ inicio, detalle, cancelar, alCerrar }: Props) {
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);

  async function confirmar() {
    setEnviando(true);
    setError(undefined);
    try {
      await cancelar();
      alCerrar();
    } catch (causa) {
      setError(causa as ErrorApi);
      setEnviando(false);
    }
  }

  return (
    <Dialogo
      titulo="¿Cancelar la cita?"
      alCerrar={alCerrar}
      acciones={
        <>
          <Boton variante="secundario" onClick={alCerrar}>
            Conservar la cita
          </Boton>
          <Boton variante="peligro" ocupado={enviando} onClick={confirmar}>
            {enviando ? 'Cancelando…' : 'Cancelar la cita'}
          </Boton>
        </>
      }
    >
      <p>
        Es la del {fechaLarga(inicio)} a las {hora(inicio)}, {detalle}. La hora quedará libre para otra persona y no se
        puede deshacer.
      </p>
      {error && <Aviso tipo="error">{error.message}</Aviso>}
    </Dialogo>
  );
}
