import { useId, useState, type FormEvent } from 'react';
import { api, ErrorApi } from '../api/cliente';
import type { Cita, Medico } from '../api/tipos';
import { fechaLarga, hora, mayusculaInicial } from '../utilidades/fechas';
import { Aviso } from './Aviso';
import { Boton } from './Boton';
import { Dialogo } from './Dialogo';
import { FichaCita } from './FichaCita';
import { aPaciente, FormularioPaciente, type DatosFormulario } from './FormularioPaciente';

type Props = {
  medico: Medico;
  inicio: string;
  /** Falso si otra persona tomó la hora mientras se llenaban los datos. */
  disponible: boolean;
  datos: DatosFormulario;
  alCambiarDatos: (datos: DatosFormulario) => void;
  /** Tras cada intento, para refrescar las horas. */
  alTerminar: () => Promise<void>;
  alAgendar: () => void;
  alCerrar: () => void;
};

/**
 * Formulario del paciente en la ventana flotante. Al agendar, muestra el código en la misma ventana.
 *
 * Las reglas no se repiten aquí: valida la API y esta ventana pone cada mensaje en su campo. Si alguien toma la
 * hora mientras tanto, avisa y permite elegir otra sin perder lo escrito.
 */
export function VentanaAgendar({
  medico,
  inicio,
  disponible,
  datos,
  alCambiarDatos,
  alTerminar,
  alAgendar,
  alCerrar,
}: Props) {
  const formulario = useId();
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);
  const [cita, setCita] = useState<Cita>();

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    setEnviando(true);
    setError(undefined);
    try {
      setCita(await api.programar({ medicoId: medico.id, inicio, paciente: aPaciente(datos), motivo: datos.motivo }));
      alAgendar();
    } catch (causa) {
      setError(causa as ErrorApi);
    } finally {
      await alTerminar();
      setEnviando(false);
    }
  }

  if (cita) {
    return (
      <Dialogo titulo="Cita agendada" alCerrar={alCerrar} acciones={<Boton onClick={alCerrar}>Listo</Boton>}>
        <Aviso tipo="exito">
          Guarde el código. Lo necesita, junto con el documento, para consultar o cancelar la cita.
        </Aviso>
        <FichaCita cita={cita} />
      </Dialogo>
    );
  }

  const horaPerdida = !disponible && !enviando;
  const mensaje = error?.message ?? (horaPerdida ? 'Esa hora ya está ocupada. Elija otra.' : undefined);

  return (
    <Dialogo
      amplio
      titulo="Datos del paciente"
      detalle={`${mayusculaInicial(fechaLarga(inicio))}, ${hora(inicio)}, con ${medico.nombre}`}
      alCerrar={alCerrar}
      acciones={
        <>
          <Boton variante="secundario" onClick={alCerrar}>
            Elegir otra hora
          </Boton>
          <Boton type="submit" form={formulario} disabled={horaPerdida} ocupado={enviando}>
            {enviando ? 'Agendando…' : 'Agendar cita'}
          </Boton>
        </>
      }
    >
      {mensaje && <Aviso tipo="error">{mensaje}</Aviso>}
      <form id={formulario} onSubmit={enviar} noValidate>
        <FormularioPaciente datos={datos} alCambiar={alCambiarDatos} errores={error?.errores} />
      </form>
    </Dialogo>
  );
}
