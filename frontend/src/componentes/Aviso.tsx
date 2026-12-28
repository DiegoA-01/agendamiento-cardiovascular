import type { ReactNode } from 'react';

type Props = { tipo?: 'error' | 'exito' | 'info'; children: ReactNode; accion?: ReactNode };

export function Aviso({ tipo = 'info', children, accion }: Props) {
  return (
    <div className={`aviso aviso-${tipo}`} role={tipo === 'error' ? 'alert' : 'status'}>
      <p>{children}</p>
      {accion}
    </div>
  );
}
