import type { ReactNode } from 'react';

type Props = { tipo?: 'error' | 'exito' | 'info'; children: ReactNode; accion?: ReactNode };

/** Mensaje dentro de la página. Los errores se anuncian de inmediato a los lectores de pantalla. */
export function Aviso({ tipo = 'info', children, accion }: Props) {
  return (
    <div className={`aviso aviso-${tipo}`} role={tipo === 'error' ? 'alert' : 'status'}>
      <p>{children}</p>
      {accion}
    </div>
  );
}
