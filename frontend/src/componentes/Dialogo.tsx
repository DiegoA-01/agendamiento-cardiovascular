import { useEffect, useId, useRef, type ReactNode } from 'react';

type Props = { titulo: string; children: ReactNode; acciones: ReactNode; alCerrar: () => void };

/** Se muestra mientras esté montado. Escape lo cierra y el foco vuelve a donde estaba. */
export function Dialogo({ titulo, children, acciones, alCerrar }: Props) {
  const ref = useRef<HTMLDialogElement>(null);
  const id = useId();

  useEffect(() => {
    const dialogo = ref.current;
    dialogo?.showModal();
    return () => dialogo?.close();
  }, []);

  return (
    <dialog
      ref={ref}
      className="dialogo"
      aria-labelledby={id}
      onCancel={(evento) => {
        evento.preventDefault();
        alCerrar();
      }}
    >
      <h2 id={id}>{titulo}</h2>
      {children}
      <div className="dialogo-acciones">{acciones}</div>
    </dialog>
  );
}
