import type { ComponentProps } from 'react';

type Props = ComponentProps<'button'> & {
  variante?: 'principal' | 'secundario' | 'peligro' | 'texto';
  ocupado?: boolean;
};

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
