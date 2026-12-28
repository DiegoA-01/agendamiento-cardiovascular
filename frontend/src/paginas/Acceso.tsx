import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router';
import { api } from '../api/cliente';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Carga } from '../componentes/Carga';
import { Marco } from '../componentes/Marco';
import { VentanaIngreso } from '../componentes/VentanaIngreso';
import { useSesion } from '../sesion/Sesion';
import { resumirHorarios } from '../utilidades/horarios';
import { useRecurso } from '../utilidades/useRecurso';

async function medicosConHorario() {
  const medicos = await api.medicos();
  return Promise.all(medicos.map(async (medico) => ({ ...medico, horarios: await api.horarios(medico.id) })));
}

/** Inicio: entrada del invitado, ingreso del médico y horarios de atención. */
export function Acceso() {
  const { sesion, vencida } = useSesion();
  const navegar = useNavigate();
  const [ingresando, setIngresando] = useState(vencida);
  const medicos = useRecurso('medicos-con-horario', medicosConHorario);

  if (sesion) return <Navigate to="/medico" replace />;

  return (
    <Marco
      inicio="/"
      cuenta={
        <Boton variante="secundario" onClick={() => setIngresando(true)}>
          Soy médico
        </Boton>
      }
    >
      <div className="acceso">
        <section className="acceso-inicio">
          <h1>Agende su cita médica</h1>
          <p>Elija médico, día y hora. No necesita crear una cuenta.</p>
          <div className="acciones">
            <Boton onClick={() => navegar('/invitado')}>Entrar como invitado</Boton>
            <Boton variante="secundario" onClick={() => navegar('/invitado/mi-cita')}>
              Consultar mi cita
            </Boton>
          </div>
        </section>
        <section>
          <h2>Horarios de atención</h2>
          {medicos.cargando && <Carga filas={4} />}
          {medicos.error && !medicos.datos && (
            <Aviso
              tipo="error"
              accion={
                <Boton variante="secundario" onClick={medicos.recargar}>
                  Reintentar
                </Boton>
              }
            >
              {medicos.error.message}
            </Aviso>
          )}
          <ul className="horarios">
            {medicos.datos?.map((medico) => (
              <li key={medico.id}>
                <b>{medico.nombre}</b>
                <span>{medico.especialidad}</span>
                {resumirHorarios(medico.horarios).map((franja) => (
                  <span key={franja}>{franja}</span>
                ))}
              </li>
            ))}
          </ul>
        </section>
      </div>
      {ingresando && <VentanaIngreso alCerrar={() => setIngresando(false)} />}
    </Marco>
  );
}
