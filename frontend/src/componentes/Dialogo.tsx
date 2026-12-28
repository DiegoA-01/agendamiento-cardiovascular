import { useEffect, useId, useRef, type ReactNode } from 'react';

type Props = {
  titulo: string;
  detalle?: ReactNode;
  children?: ReactNode;
  acciones: ReactNode;
  alCerrar: () => void;
  amplio?: boolean;
};

/**
 * Ventana flotante. Se muestra mientras esté montada, y en el celular ocupa la parte baja de la pantalla.
 * Se cierra con la equis o con Escape. Tocar afuera no la cierra, para no perder lo escrito.
 */
export function Dialogo({ titulo, detalle, children, acciones, alCerrar, amplio = false }: Props) {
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
      className={amplio ? 'dialogo dialogo-amplio' : 'dialogo'}
      aria-labelledby={id}
      onCancel={(evento) => {
        evento.preventDefault();
        alCerrar();
      }}
    >
      <div className="dialogo-cabecera">
        <div>
          <h2 id={id}>{titulo}</h2>
          {detalle && <p>{detalle}</p>}
        </div>
        <button type="button" className="boton-icono" aria-label="Cerrar ventana" onClick={alCerrar}>
          <svg width="16" height="16" viewBox="0 0 16 16" aria-hidden="true">
            <path d="M3 3l10 10M13 3L3 13" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" />
          </svg>
        </button>
      </div>
      {children && <div className="dialogo-cuerpo">{children}</div>}
      <div className="dialogo-acciones">{acciones}</div>
    </dialog>
  );
}
