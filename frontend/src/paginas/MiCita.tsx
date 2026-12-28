import { useState, type FormEvent } from 'react';
import { api, ErrorApi } from '../api/cliente';
import type { Cita, Identificacion } from '../api/tipos';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Campo } from '../componentes/Campo';
import { ConfirmarCancelacion } from '../componentes/ConfirmarCancelacion';
import { FichaCita } from '../componentes/FichaCita';
import { ahoraEnBogota } from '../utilidades/fechas';

type Encontrada = { cita: Cita; datos: Identificacion };

export function MiCita() {
  const [datos, setDatos] = useState<Identificacion>({ documento: '', codigo: '' });
  const [encontrada, setEncontrada] = useState<Encontrada>();
  const [error, setError] = useState<ErrorApi>();
  const [buscando, setBuscando] = useState(false);
  const [confirmando, setConfirmando] = useState(false);

  async function buscar(evento: FormEvent) {
    evento.preventDefault();
    setBuscando(true);
    setError(undefined);
    setEncontrada(undefined);
    try {
      setEncontrada({ cita: await api.consultar(datos), datos });
    } catch (causa) {
      setError(causa as ErrorApi);
    } finally {
      setBuscando(false);
    }
  }

  const cita = encontrada?.cita;
  const cancelable = cita?.estado === 'PROGRAMADA' && cita.inicio > ahoraEnBogota();

  return (
    <>
      <h1>Mi cita</h1>
      <div className="mi-cita">
        <section className="panel">
          <h2>Buscar la cita</h2>
          <form onSubmit={buscar} noValidate>
            <Campo
              etiqueta="Documento del paciente"
              autoComplete="off"
              value={datos.documento}
              onChange={(e) => setDatos({ ...datos, documento: e.target.value })}
              error={error?.errores.documento}
            />
            <Campo
              etiqueta="Código de la cita"
              ayuda="Son 10 letras y números. Apareció al agendar."
              autoComplete="off"
              autoCapitalize="characters"
              value={datos.codigo}
              onChange={(e) => setDatos({ ...datos, codigo: e.target.value })}
              error={error?.errores.codigo}
            />
            {error && Object.keys(error.errores).length === 0 && <Aviso tipo="error">{error.message}</Aviso>}
            <Boton type="submit" ocupado={buscando}>
              {buscando ? 'Buscando…' : 'Buscar cita'}
            </Boton>
          </form>
        </section>
        {encontrada && cita && (
          <section className="panel" aria-label="Cita encontrada">
            <FichaCita cita={cita} />
            {cancelable && (
              <Boton variante="peligro" onClick={() => setConfirmando(true)}>
                Cancelar esta cita
              </Boton>
            )}
            {cita.estado === 'CANCELADA' && <Aviso>La cita está cancelada y la hora quedó libre.</Aviso>}
          </section>
        )}
      </div>
      {confirmando && encontrada && (
        <ConfirmarCancelacion
          inicio={encontrada.cita.inicio}
          detalle={`con ${encontrada.cita.medico}`}
          cancelar={async () => {
            const cancelada = await api.cancelar(encontrada.datos);
            setEncontrada({ ...encontrada, cita: cancelada });
          }}
          alCerrar={() => setConfirmando(false)}
        />
      )}
    </>
  );
}
