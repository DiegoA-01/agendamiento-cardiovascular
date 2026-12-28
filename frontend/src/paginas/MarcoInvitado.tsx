import { NavLink, Outlet, useNavigate } from 'react-router';
import { Boton } from '../componentes/Boton';
import { Marco } from '../componentes/Marco';

/** Navegación común de las pantallas del invitado. */
export function MarcoInvitado() {
  const navegar = useNavigate();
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
          <Boton variante="secundario" onClick={() => navegar('/')}>
            Salir
          </Boton>
        </>
      }
    >
      <Outlet />
    </Marco>
  );
}
