import { Link, NavLink, Outlet } from 'react-router';
import { Marco } from '../componentes/Marco';

export function MarcoInvitado() {
  return (
    <Marco
      inicio="/invitado"
      navegacion={
        <>
          <NavLink to="/invitado" end>
            Agendar cita
          </NavLink>
          <NavLink to="/invitado/mi-cita">Mi cita</NavLink>
        </>
      }
      cuenta={
        <>
          <span>Invitado</span>
          <Link to="/">Salir</Link>
        </>
      }
    >
      <Outlet />
    </Marco>
  );
}
