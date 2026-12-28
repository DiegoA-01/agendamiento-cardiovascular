import { useState } from 'react';
import { api } from '../api/cliente';
import type { Horario } from '../api/tipos';
import { Aviso } from '../componentes/Aviso';
import { Boton } from '../componentes/Boton';
import { Carga } from '../componentes/Carga';
import { FORMULARIO_VACIO } from '../componentes/FormularioPaciente';
import { ListaMedicos } from '../componentes/ListaMedicos';
import { RejillaCupos } from '../componentes/RejillaCupos';
import { SelectorSemana } from '../componentes/SelectorSemana';
import { VentanaAgendar } from '../componentes/VentanaAgendar';
import { ahoraEnBogota, diaDeSemana, fechaLarga, hoyEnBogota, mayusculaInicial, sumarDias } from '../utilidades/fechas';
import { useRecurso } from '../utilidades/useRecurso';

const REFRESCAR_CUPOS_MS = 30_000;

/** Primer día en que el médico atiende, contando desde la fecha dada. */
function siguienteDiaDeAtencion(desde: string, horarios: Horario[]): string {
  const dias = Array.from({ length: 7 }, (_, i) => sumarDias(desde, i));
  return dias.find((dia) => horarios.some((turno) => turno.dia === diaDeSemana(dia))) ?? desde;
}

/**
 * Panel del invitado: médico, día y hora. Al elegir una hora se abre `VentanaAgendar`.
 *
 * Lo que se deduce no se guarda: el médico y la fecha iniciales salen de los datos cargados, y el estado solo
 * recuerda lo que la persona eligió. Las horas se refrescan cada 30 segundos.
 */
export function Agendar() {
  const hoy = hoyEnBogota();
  const [medicoElegido, setMedicoElegido] = useState<number>();
  const [fechaElegida, setFechaElegida] = useState<string>();
  const [inicio, setInicio] = useState<string>();
  // Aquí y no en la ventana: si la persona cambia de hora, no vuelve a escribir sus datos.
  const [datos, setDatos] = useState(FORMULARIO_VACIO);

  const medicos = useRecurso('medicos', api.medicos);
  const medicoId = medicoElegido ?? medicos.datos?.[0]?.id;
  const medico = medicos.datos?.find(({ id }) => id === medicoId);
  const horarios = useRecurso(medicoId ? `horarios-${medicoId}` : null, () => api.horarios(medicoId!));
  const fecha = fechaElegida ?? (horarios.datos ? siguienteDiaDeAtencion(hoy, horarios.datos) : hoy);
  const cupos = useRecurso(
    horarios.datos ? `cupos-${medicoId}-${fecha}` : null,
    () => api.disponibilidad(medicoId!, fecha),
    REFRESCAR_CUPOS_MS,
  );

  const libres = cupos.datos?.filter((cupo) => cupo.estado === 'DISPONIBLE') ?? [];
  const fallo = [medicos, horarios, cupos].find(({ error, datos: previos }) => error && !previos);

  /** Motivo por el que un día no se puede elegir, o `undefined` si se puede. */
  function bloqueo(dia: string) {
    if (dia < hoy) return 'ya pasó';
    if (horarios.datos && !horarios.datos.some((turno) => turno.dia === diaDeSemana(dia))) return 'no atiende';
    return undefined;
  }

  function elegirMedico(id: number) {
    setMedicoElegido(id);
    setFechaElegida(undefined);
  }

  return (
    <>
      <div className="titulo">
        <div>
          <h1>Agendar cita</h1>
          <p>Elija una hora disponible para escribir los datos del paciente.</p>
        </div>
      </div>

      <section aria-label="Médico">
        {medicos.datos ? (
          <ListaMedicos medicos={medicos.datos} elegido={medicoId} alElegir={elegirMedico} />
        ) : (
          !medicos.error && <Carga filas={4} clase="medico" />
        )}
      </section>

      {fallo && (
        <Aviso
          tipo="error"
          accion={
            <Boton variante="secundario" onClick={fallo.recargar}>
              Reintentar
            </Boton>
          }
        >
          {fallo.error?.message}
        </Aviso>
      )}

      {medicos.datos && (
        <section className="hoja" aria-label="Día y hora">
          <SelectorSemana fecha={fecha} hoy={hoy} alCambiar={setFechaElegida} bloqueo={bloqueo} />
          <div className="cupos-resumen">
            <h2>{mayusculaInicial(fechaLarga(fecha))}</h2>
            <p aria-live="polite">
              {cupos.datos && (libres.length === 1 ? '1 hora disponible' : `${libres.length} horas disponibles`)}
            </p>
          </div>
          {cupos.datos ? (
            <RejillaCupos cupos={cupos.datos} alElegir={setInicio} />
          ) : (
            !fallo && <Carga filas={12} clase="cupo" />
          )}
          {cupos.datos?.some((cupo) => cupo.estado === 'SIN_ANTICIPACION' && cupo.inicio > ahoraEnBogota()) && (
            <p className="campo-ayuda">Las citas se agendan con al menos 2 horas de anticipación.</p>
          )}
          {cupos.datos && libres.length === 0 && horarios.datos && (
            <Aviso
              accion={
                <Boton
                  variante="secundario"
                  onClick={() => setFechaElegida(siguienteDiaDeAtencion(sumarDias(fecha, 1), horarios.datos!))}
                >
                  Ver siguiente día
                </Boton>
              }
            >
              No quedan horas este día.
            </Aviso>
          )}
        </section>
      )}

      {inicio && medico && (
        <VentanaAgendar
          medico={medico}
          inicio={inicio}
          disponible={libres.some((cupo) => cupo.inicio === inicio)}
          agendar={api.programar}
          volver="Elegir otra hora"
          datos={datos}
          alCambiarDatos={setDatos}
          alTerminar={cupos.recargar}
          alAgendar={() => setDatos(FORMULARIO_VACIO)}
          alCerrar={() => setInicio(undefined)}
        />
      )}
    </>
  );
}
