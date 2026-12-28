import { useId, type ComponentProps, type ReactNode } from 'react';

type Comunes = { etiqueta: string; ayuda?: string; error?: string; ancho?: boolean };
type Accesibles = { id: string; 'aria-invalid'?: true; 'aria-describedby'?: string };

/** Etiqueta, nota y error, iguales para cualquier tipo de control. */
function Envoltura({ etiqueta, ayuda, error, ancho, children }: Comunes & { children: (a: Accesibles) => ReactNode }) {
  const id = useId();
  const nota = error ?? ayuda;
  return (
    <div className={ancho ? 'campo campo-ancho' : 'campo'}>
      <label htmlFor={id}>{etiqueta}</label>
      {children({
        id,
        'aria-invalid': error ? true : undefined,
        'aria-describedby': nota ? `${id}-nota` : undefined,
      })}
      {nota && (
        <p id={`${id}-nota`} className={error ? 'campo-error' : 'campo-ayuda'}>
          {nota}
        </p>
      )}
    </div>
  );
}

type PropsCampo = Omit<ComponentProps<'input'>, 'id'> & Comunes & { sugerencias?: string[] };

/** Campo de texto. `sugerencias` muestra una lista, pero permite escribir otro valor. */
export function Campo({ etiqueta, ayuda, error, ancho, sugerencias, ...resto }: PropsCampo) {
  return (
    <Envoltura {...{ etiqueta, ayuda, error, ancho }}>
      {(accesibles) => (
        <>
          <input {...resto} {...accesibles} list={sugerencias && `${accesibles.id}-lista`} />
          {sugerencias && (
            <datalist id={`${accesibles.id}-lista`}>
              {sugerencias.map((valor) => (
                <option key={valor} value={valor} />
              ))}
            </datalist>
          )}
        </>
      )}
    </Envoltura>
  );
}

type PropsLista = Omit<ComponentProps<'select'>, 'id'> & Comunes;

/** Lista desplegable. */
export function CampoLista({ etiqueta, ayuda, error, ancho, ...resto }: PropsLista) {
  return (
    <Envoltura {...{ etiqueta, ayuda, error, ancho }}>
      {(accesibles) => <select {...resto} {...accesibles} />}
    </Envoltura>
  );
}

type PropsTexto = Omit<ComponentProps<'textarea'>, 'id'> & Comunes;

/** Texto de varias líneas. */
export function CampoTexto({ etiqueta, ayuda, error, ancho, ...resto }: PropsTexto) {
  return (
    <Envoltura {...{ etiqueta, ayuda, error, ancho }}>
      {(accesibles) => <textarea rows={3} {...resto} {...accesibles} />}
    </Envoltura>
  );
}
