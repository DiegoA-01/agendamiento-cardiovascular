import { BrowserRouter, Navigate, Route, Routes } from 'react-router';
import { Acceso } from './paginas/Acceso';
import { AgendaMedico } from './paginas/AgendaMedico';
import { Agendar } from './paginas/Agendar';
import { MarcoInvitado } from './paginas/MarcoInvitado';
import { MiCita } from './paginas/MiCita';
import { ProveedorSesion } from './sesion/Sesion';

/**
 * Rutas de la aplicación.
 *
 * /                 inicio: entrar como invitado o como médico
 * /invitado         agendar una cita
 * /invitado/mi-cita consultar o cancelar con documento y teléfono
 * /medico           agenda del médico, exige sesión
 */
export function App() {
  return (
    <ProveedorSesion>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Acceso />} />
          <Route path="/invitado" element={<MarcoInvitado />}>
            <Route index element={<Agendar />} />
            <Route path="mi-cita" element={<MiCita />} />
          </Route>
          <Route path="/medico" element={<AgendaMedico />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </ProveedorSesion>
  );
}
