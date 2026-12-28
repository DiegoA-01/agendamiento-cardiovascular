import { useState, type FormEvent } from 'react';
import { api, ErrorApi } from '../api/cliente';
import type { Cita, Identificacion } from '../api/tipos';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Campo } from '../componentes/Campo';
import { ConfirmarCancelacion } from '../componentes/ConfirmarCancelacion';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';

type Consulta = { datos: Identificacion; citas: Cita[]; cancelada: boolean };

/**
 * Consulta y cancelación del invitado, con su documento y el teléfono que dio al agendar.
 * Si no coinciden, la API no dice cuál de los dos falló.
 */
export function MiCita() {
  const [datos, setDatos] = useState<Identificacion>({ documento: '', telefono: '' });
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
      setConsulta({ datos, citas: await api.consultar(datos), cancelada: false });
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
          <p>Vea o cancele sus próximas citas.</p>
        </div>
      </div>
      <form className="hoja" onSubmit={buscar} noValidate>
        <Campo
          etiqueta="Documento del paciente"
          autoComplete="off"
          value={datos.documento}
          onChange={(e) => setDatos({ ...datos, documento: e.target.value })}
          error={error?.errores.documento}
        />
        <Campo
          etiqueta="Teléfono"
          ayuda="El mismo que dio al agendar."
          type="tel"
          autoComplete="tel-national"
          value={datos.telefono}
          onChange={(e) => setDatos({ ...datos, telefono: e.target.value })}
          error={error?.errores.telefono}
        />
        {error && Object.keys(error.errores).length === 0 && <Aviso tipo="error">{error.message}</Aviso>}
        <Boton type="submit" ocupado={buscando}>
          {buscando ? 'Buscando…' : 'Buscar citas'}
        </Boton>
      </form>

      {consulta?.cancelada && <Aviso tipo="exito">La cita está cancelada y la hora quedó libre.</Aviso>}
      {consulta && consulta.citas.length === 0 && !consulta.cancelada && (
        <Aviso>No encontramos citas próximas con ese documento y ese teléfono.</Aviso>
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
            await api.cancelar(porCancelar.id, consulta.datos);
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
