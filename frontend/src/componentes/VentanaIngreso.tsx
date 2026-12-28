import { useId, useState, type FormEvent } from 'react';
import { ErrorApi } from '../api/cliente';
import { useSesion } from '../sesion/Sesion';
import { Aviso } from './Aviso';
import { Boton } from './Boton';
import { Campo } from './Campo';
import { Dialogo } from './Dialogo';

/** Ingreso del médico. Si falla, conserva el correo y borra la contraseña. */
export function VentanaIngreso({ alCerrar }: { alCerrar: () => void }) {
  const { vencida, ingresar } = useSesion();
  const formulario = useId();
  const [correo, setCorreo] = useState('');
  const [clave, setClave] = useState('');
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    setEnviando(true);
    setError(undefined);
    try {
      await ingresar(correo, clave);
    } catch (causa) {
      setError(causa as ErrorApi);
      setClave('');
      setEnviando(false);
    }
  }

  return (
    <Dialogo
      titulo="Ingreso para médicos"
      alCerrar={alCerrar}
      acciones={
        <>
          <Boton variante="secundario" onClick={alCerrar}>
            Volver
          </Boton>
          <Boton type="submit" form={formulario} ocupado={enviando}>
            {enviando ? 'Ingresando…' : 'Ingresar'}
          </Boton>
        </>
      }
    >
      {vencida && !error && <Aviso>Su sesión venció. Ingrese de nuevo.</Aviso>}
      {error && Object.keys(error.errores).length === 0 && <Aviso tipo="error">{error.message}</Aviso>}
      <form id={formulario} onSubmit={enviar} noValidate>
        <Campo
          etiqueta="Correo"
          type="email"
          autoComplete="username"
          value={correo}
          onChange={(e) => setCorreo(e.target.value)}
          error={error?.errores.correo}
        />
        <Campo
          etiqueta="Contraseña"
          type="password"
          autoComplete="current-password"
          value={clave}
          onChange={(e) => setClave(e.target.value)}
          error={error?.errores.clave}
        />
      </form>
    </Dialogo>
  );
}
