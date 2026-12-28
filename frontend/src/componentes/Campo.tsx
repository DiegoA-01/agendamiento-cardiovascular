import { useId, type ComponentProps } from 'react';

type Props = Omit<ComponentProps<'input'>, 'id'> & { etiqueta: string; ayuda?: string; error?: string };

export function Campo({ etiqueta, ayuda, error, ...resto }: Props) {
  const id = useId();
  const nota = error ?? ayuda;
  return (
    <div className="campo">
      <label htmlFor={id}>{etiqueta}</label>
      <input
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={nota ? `${id}-nota` : undefined}
        {...resto}
      />
      {nota && (
        <p id={`${id}-nota`} className={error ? 'campo-error' : 'campo-ayuda'}>
          {nota}
        </p>
      )}
    </div>
  );
}
