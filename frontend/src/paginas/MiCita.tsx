import { useState, type FormEvent } from 'react';
import { api, ErrorApi } from '../api/cliente';
import type { Cita } from '../api/tipos';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Campo } from '../componentes/Campo';
import { ConfirmarCancelacion } from '../componentes/ConfirmarCancelacion';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';

type Consulta = { documento: string; citas: Cita[]; cancelada: boolean };

/**
 * Consulta y cancelación del invitado, solo con su documento.
 * Como el documento no es secreto, la API devuelve las citas próximas sin datos de la persona.
 */
export function MiCita() {
  const [documento, setDocumento] = useState('');
  const [consulta, setConsulta] = useState<Consulta>();
  const [porCancelar, setPorCancelar] = useState<Cita>();
  const [error, setError] = useState<ErrorApi>();
  const [buscando, setBuscando] = useState(false);

  async function buscar(evento: FormEvent) {
    evento.preventDefault();
    setBuscando(true);
    setError(undefined);
    setConsulta(undefined);
    try {
      setConsulta({ documento, citas: await api.consultar(documento), cancelada: false });
    } catch (causa) {
      setError(causa as ErrorApi);
    } finally {
      setBuscando(false);
    }
  }

  return (
    <div className="angosta">
      <div className="titulo">
        <div>
          <h1>Mi cita</h1>
          <p>Escriba su documento para ver sus próximas citas o cancelarlas.</p>
        </div>
      </div>
      <form className="hoja" onSubmit={buscar} noValidate>
        <Campo
          etiqueta="Documento del paciente"
          autoComplete="off"
          value={documento}
          onChange={(e) => setDocumento(e.target.value)}
          error={error?.errores.documento}
        />
        {error && Object.keys(error.errores).length === 0 && <Aviso tipo="error">{error.message}</Aviso>}
        <Boton type="submit" ocupado={buscando}>
          {buscando ? 'Buscando…' : 'Buscar citas'}
        </Boton>
      </form>

      {consulta?.cancelada && <Aviso tipo="exito">La cita está cancelada y la hora quedó libre.</Aviso>}
      {consulta && consulta.citas.length === 0 && !consulta.cancelada && (
        <Aviso>No encontramos citas próximas con ese documento.</Aviso>
      )}
      {consulta && consulta.citas.length > 0 && (
        <section>
          <h2>Próximas citas</h2>
          <ul className="lista-citas">
            {consulta.citas.map((cita) => (
              <li key={cita.id}>
                <div>
                  <b>
                    {mayusculaInicial(fechaLarga(cita.inicio))}, {hora(cita.inicio)}
                  </b>
                  <span>
                    {cita.medico}, {cita.especialidad.toLowerCase()}
                  </span>
                </div>
                <Boton variante="peligro" onClick={() => setPorCancelar(cita)}>
                  Cancelar cita
                </Boton>
              </li>
            ))}
          </ul>
        </section>
      )}

      {consulta && porCancelar && (
        <ConfirmarCancelacion
          inicio={porCancelar.inicio}
          detalle={`con ${porCancelar.medico}`}
          cancelar={async () => {
            await api.cancelar(porCancelar.id, consulta.documento);
            setConsulta({
              ...consulta,
              citas: consulta.citas.filter(({ id }) => id !== porCancelar.id),
              cancelada: true,
            });
          }}
          alCerrar={() => setPorCancelar(undefined)}
        />
      )}
    </div>
  );
}
