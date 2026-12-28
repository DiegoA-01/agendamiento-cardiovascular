/** Ocupa el lugar del contenido mientras llega. */
export function Carga({ filas, clase = 'carga-fila' }: { filas: number; clase?: string }) {
  return (
    <div className={clase === 'cupo' ? 'cupos' : 'carga'} role="status" aria-label="Cargando">
      {Array.from({ length: filas }, (_, i) => (
        <span key={i} className={`${clase} carga-bloque`} />
      ))}
    </div>
  );
}
