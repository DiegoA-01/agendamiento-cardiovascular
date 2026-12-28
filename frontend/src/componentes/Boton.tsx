import type { ComponentProps } from 'react';

type Props = ComponentProps<'button'> & {
  variante?: 'principal' | 'secundario' | 'peligro';
  ocupado?: boolean;
};

/** Único botón de la aplicación: todas las variantes miden lo mismo. */
export function Boton({ variante = 'principal', ocupado = false, disabled, type = 'button', ...resto }: Props) {
  return (
    <button
      type={type}
      className={`boton boton-${variante}`}
      disabled={disabled || ocupado}
      aria-busy={ocupado || undefined}
      {...resto}
    />
  );
}
