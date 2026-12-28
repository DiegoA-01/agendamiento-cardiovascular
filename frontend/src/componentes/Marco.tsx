import type { ReactNode } from 'react';
import { Link } from 'react-router';

type Props = { inicio: string; navegacion?: ReactNode; cuenta?: ReactNode; children: ReactNode };

/** Barra superior y contenido, comunes a todas las pantallas. */
export function Marco({ inicio, navegacion, cuenta, children }: Props) {
  return (
    <>
      <a className="saltar" href="#contenido">
        Ir al contenido
      </a>
      <header className="barra">
        <div className="barra-interior">
          <Link to={inicio} className="marca">
            <img src="/icono.svg" alt="" width="28" height="28" />
            <span>
              Consulta Externa <small>Instituto Cardiovascular</small>
            </span>
          </Link>
          {navegacion && (
            <nav className="barra-nav" aria-label="Principal">
              {navegacion}
            </nav>
          )}
          {cuenta && <div className="barra-cuenta">{cuenta}</div>}
        </div>
      </header>
      <main id="contenido" tabIndex={-1} className="lienzo">
        {children}
      </main>
    </>
  );
}
