import type { Genero, Paciente } from '../api/tipos';
import { Campo, CampoLista, CampoTexto } from './Campo';

/** Lo que se escribe, siempre texto. */
export type DatosFormulario = Record<Exclude<keyof Paciente, 'genero'> | 'motivo', string> & { genero: Genero | '' };

export const FORMULARIO_VACIO: DatosFormulario = {
  documento: '',
  nombres: '',
  apellidos: '',
  telefono: '',
  correo: '',
  edad: '',
  genero: '',
  eps: '',
  motivo: '',
};

/** Sugerencias: se puede escribir otra. */
const EPS = [
  'Nueva EPS', 'EPS Sura', 'EPS Sanitas', 'Salud Total', 'Compensar', 'Famisanar', 'Coosalud', 'Mutual Ser',
  'Aliansalud', 'Servicio Occidental de Salud', 'Comfenalco Valle', 'Savia Salud', 'Capital Salud', 'Asmet Salud',
  'Cajacopi', 'Emssanar', 'Particular',
];

/** Convierte lo escrito al formato de la API. Lo vacío va como `null`, para que la API pida el dato. */
export function aPaciente(datos: DatosFormulario): Paciente {
  return {
    documento: datos.documento,
    nombres: datos.nombres,
    apellidos: datos.apellidos,
    telefono: datos.telefono,
    correo: datos.correo,
    edad: datos.edad === '' ? null : Number(datos.edad),
    genero: datos.genero || null,
    eps: datos.eps,
  };
}

type Props = {
  datos: DatosFormulario;
  alCambiar: (datos: DatosFormulario) => void;
  /** Claves como las envía la API: "paciente.nombres", "motivo". */
  errores?: Record<string, string>;
};

/** Campos del paciente. No guarda nada: recibe los datos y avisa cada cambio a quien lo usa. */
export function FormularioPaciente({ datos, alCambiar, errores = {} }: Props) {
  function campo(nombre: keyof DatosFormulario) {
    return {
      value: datos[nombre],
      onChange: (evento: { target: { value: string } }) => alCambiar({ ...datos, [nombre]: evento.target.value }),
      error: errores[nombre === 'motivo' ? nombre : `paciente.${nombre}`],
    };
  }

  return (
    <div className="campos">
      <Campo etiqueta="Nombres" autoComplete="given-name" {...campo('nombres')} />
      <Campo etiqueta="Apellidos" autoComplete="family-name" {...campo('apellidos')} />
      <Campo etiqueta="Documento" autoComplete="off" {...campo('documento')} />
      <Campo etiqueta="Teléfono" type="tel" autoComplete="tel-national" {...campo('telefono')} />
      <Campo etiqueta="Correo" type="email" autoComplete="email" ancho {...campo('correo')} />
      <Campo
        etiqueta="Edad"
        inputMode="numeric"
        maxLength={3}
        autoComplete="off"
        {...campo('edad')}
        onChange={(evento) => alCambiar({ ...datos, edad: evento.target.value.replace(/\D/g, '') })}
      />
      <CampoLista etiqueta="Género" {...campo('genero')}>
        <option value="">Elija uno</option>
        <option value="FEMENINO">Femenino</option>
        <option value="MASCULINO">Masculino</option>
      </CampoLista>
      <Campo etiqueta="EPS" autoComplete="off" sugerencias={EPS} ancho {...campo('eps')} />
      <CampoTexto etiqueta="Motivo de consulta" maxLength={500} ancho {...campo('motivo')} />
    </div>
  );
}
