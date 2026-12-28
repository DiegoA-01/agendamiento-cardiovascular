import { useId, useState, type FormEvent } from 'react';
import { ErrorApi } from '../api/cliente';
import type { CitaAgenda, Novedad } from '../api/tipos';
import { hora } from '../utilidades/fechas';
import { nombreCompleto } from '../utilidades/paciente';
import { Aviso } from './Aviso';
import { Boton } from './Boton';
import { CampoLista, CampoTexto } from './Campo';
import { Dialogo } from './Dialogo';

type Props = {
  cita: CitaAgenda;
  /** Solo cuando ya llegó la hora de la cita y sigue programada. */
  puedeInformarNovedad: boolean;
  guardar: (novedad: Novedad | null, observacion: string) => Promise<void>;
  alCerrar: () => void;
};

/**
 * Nota del médico sobre una cita. Si el paciente no llegó o llegó tarde, también libera la hora.
 * El paciente nunca ve esta nota.
 */
export function VentanaObservacion({ cita, puedeInformarNovedad, guardar, alCerrar }: Props) {
  const formulario = useId();
  const [novedad, setNovedad] = useState<Novedad | ''>('');
  const [observacion, setObservacion] = useState(cita.observacion ?? '');
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    setEnviando(true);
    setError(undefined);
    try {
      await guardar(novedad || null, observacion);
    } catch (causa) {
      setError(causa as ErrorApi);
      setEnviando(false);
    }
  }

  return (
    <Dialogo
      titulo="Registrar observación"
      detalle={`${nombreCompleto(cita.paciente)}, ${hora(cita.inicio)}`}
      alCerrar={alCerrar}
      acciones={
        <>
          <Boton variante="secundario" onClick={alCerrar}>
            Volver
          </Boton>
          <Boton type="submit" form={formulario} ocupado={enviando}>
            {enviando ? 'Guardando…' : 'Guardar'}
          </Boton>
        </>
      }
    >
      {error && Object.keys(error.errores).length === 0 && <Aviso tipo="error">{error.message}</Aviso>}
      <form id={formulario} onSubmit={enviar} noValidate>
        {puedeInformarNovedad && (
          <CampoLista
            etiqueta="¿Qué pasó con la cita?"
            ayuda={novedad ? 'La hora quedará libre para otra persona. No se puede deshacer.' : undefined}
            value={novedad}
            onChange={(e) => setNovedad(e.target.value as Novedad | '')}
          >
            <option value="">Nada, solo dejar una nota</option>
            <option value="LLEGO_TARDE">Llegó tarde y no se atendió</option>
            <option value="NO_ASISTIO">No se presentó</option>
          </CampoLista>
        )}
        <CampoTexto
          etiqueta="Observación"
          maxLength={500}
          value={observacion}
          onChange={(e) => setObservacion(e.target.value)}
          error={error?.errores.observacion}
        />
      </form>
    </Dialogo>
  );
}
