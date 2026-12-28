import type { ReactNode } from 'react';
import {
  fechaLarga,
  lunesDe,
  mayusculaInicial,
  nombreDiaCorto,
  nombreMes,
  numeroDia,
  semanaDe,
  sumarDias,
} from '../utilidades/fechas';

type Props = {
  fecha: string;
  hoy: string;
  alCambiar: (fecha: string) => void;
  /** Motivo por el que un día no se puede elegir. */
  bloqueo?: (fecha: string) => string | undefined;
  detalle?: (fecha: string) => ReactNode;
  permitePasado?: boolean;
};

/** Semana de lunes a domingo. La comparten el invitado, que no puede ir al pasado, y el médico, que sí. */
export function SelectorSemana({ fecha, hoy, alCambiar, bloqueo, detalle, permitePasado = false }: Props) {
  const enPrimeraSemana = !permitePasado && lunesDe(fecha) <= lunesDe(hoy);

  /** Conserva el mismo día de la semana, o pasa al primero que se pueda elegir. */
  function moverSemana(dias: number) {
    const destino = sumarDias(fecha, dias);
    const candidatos = [destino, ...semanaDe(destino)];
    alCambiar(candidatos.find((dia) => !bloqueo?.(dia)) ?? destino);
  }

  return (
    <div className="semana">
      <div className="semana-cabecera">
        <strong>{mayusculaInicial(nombreMes(fecha))}</strong>
        <div>
          <button
            type="button"
            className="boton-icono"
            aria-label="Semana anterior"
            disabled={enPrimeraSemana}
            onClick={() => moverSemana(-7)}
          >
            <Flecha giro={180} />
          </button>
          <button type="button" className="boton-icono" aria-label="Semana siguiente" onClick={() => moverSemana(7)}>
            <Flecha giro={0} />
          </button>
        </div>
      </div>
      <div className="semana-dias" role="group" aria-label="Día">
        {semanaDe(fecha).map((dia) => {
          const motivo = bloqueo?.(dia);
          return (
            <button
              key={dia}
              type="button"
              className="dia"
              aria-pressed={dia === fecha}
              aria-label={motivo ? `${fechaLarga(dia)}, ${motivo}` : fechaLarga(dia)}
              title={motivo}
              disabled={motivo !== undefined}
              data-hoy={dia === hoy || undefined}
              onClick={() => alCambiar(dia)}
            >
              <span>{nombreDiaCorto(dia)}</span>
              <b>{numeroDia(dia)}</b>
              {detalle && <small>{detalle(dia)}</small>}
            </button>
          );
        })}
      </div>
    </div>
  );
}

function Flecha({ giro }: { giro: number }) {
  return (
    <svg width="16" height="16" viewBox="0 0 16 16" aria-hidden="true" style={{ rotate: `${giro}deg` }}>
      <path d="M6 3l5 5-5 5" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" />
    </svg>
  );
}
