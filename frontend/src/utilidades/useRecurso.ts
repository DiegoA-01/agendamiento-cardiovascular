import { useCallback, useEffect, useRef, useState } from 'react';
import { ErrorApi } from '../api/cliente';

type Estado<T> = { clave: string; datos?: T; error?: ErrorApi };

/**
 * Carga datos y los vuelve a pedir cuando cambia la clave.
 * Con clave nula no pide nada. Una respuesta que llega tarde se descarta.
 */
export function useRecurso<T>(clave: string | null, cargar: () => Promise<T>, refrescarCadaMs?: number) {
  const [estado, setEstado] = useState<Estado<T>>();
  const cargarActual = useRef(cargar);
  const pedido = useRef(0);

  useEffect(() => {
    cargarActual.current = cargar;
  });

  const recargar = useCallback(async () => {
    if (clave === null) return;
    const numero = ++pedido.current;
    try {
      const datos = await cargarActual.current();
      if (numero === pedido.current) setEstado({ clave, datos });
    } catch (causa) {
      if (numero !== pedido.current) return;
      const error = causa instanceof ErrorApi ? causa : new ErrorApi(0, 'ERROR', 'Algo falló. Intente de nuevo.');
      // Si ya había datos de esta misma clave se conservan junto al error.
      setEstado((previo) => ({ clave, datos: previo?.clave === clave ? previo.datos : undefined, error }));
    }
  }, [clave]);

  useEffect(() => {
    void recargar();
    if (!refrescarCadaMs) return;
    const reloj = setInterval(() => void recargar(), refrescarCadaMs);
    return () => clearInterval(reloj);
  }, [recargar, refrescarCadaMs]);

  const vigente = estado?.clave === clave ? estado : undefined;
  return {
    datos: vigente?.datos,
    error: vigente?.error,
    cargando: clave !== null && !vigente,
    recargar,
  };
}
