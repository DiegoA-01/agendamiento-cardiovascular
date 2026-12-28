import { useState, type FormEvent } from 'react';
import { Navigate, useNavigate } from 'react-router';
import { ErrorApi } from '../api/cliente';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Campo } from '../componentes/Campo';
import { Marco } from '../componentes/Marco';
import { useSesion } from '../sesion/Sesion';

export function Acceso() {
  const { sesion, vencida, ingresar } = useSesion();
  const navegar = useNavigate();
  const [correo, setCorreo] = useState('');
  const [clave, setClave] = useState('');
  const [error, setError] = useState<ErrorApi>();
  const [enviando, setEnviando] = useState(false);

  if (sesion) return <Navigate to="/medico" replace />;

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
    <Marco inicio="/">
      <div className="acceso">
        <section className="acceso-invitado">
          <h1>Agende su cita médica</h1>
          <p>Elija médico, día y hora. No necesita crear una cuenta.</p>
          <Boton onClick={() => navegar('/invitado')}>Entrar como invitado</Boton>
          <Boton variante="texto" onClick={() => navegar('/invitado/mi-cita')}>
            Consultar o cancelar una cita
          </Boton>
        </section>
        <section className="panel">
          <h2>Ingreso para médicos</h2>
          {vencida && !error && <Aviso>Su sesión venció. Ingrese de nuevo.</Aviso>}
          {error && Object.keys(error.errores).length === 0 && <Aviso tipo="error">{error.message}</Aviso>}
          <form onSubmit={enviar} noValidate>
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
            <Boton type="submit" variante="secundario" ocupado={enviando}>
              {enviando ? 'Ingresando…' : 'Ingresar'}
            </Boton>
          </form>
        </section>
      </div>
    </Marco>
  );
}
