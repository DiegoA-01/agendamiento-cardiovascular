import { createContext, use, useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { api } from '../api/cliente';
import type { Sesion } from '../api/tipos';

/** sessionStorage: la sesión termina al cerrar la pestaña. */
const LLAVE = 'agenda.sesion';

type Valor = {
  sesion: Sesion | null;
  vencida: boolean;
  ingresar: (correo: string, clave: string) => Promise<void>;
  salir: () => void;
  vencer: () => void;
};

const Contexto = createContext<Valor | null>(null);

/** Recupera la sesión al recargar la página, solo si aún no ha vencido. */
function leerGuardada(): Sesion | null {
  try {
    const sesion = JSON.parse(sessionStorage.getItem(LLAVE) ?? 'null') as Sesion | null;
    return sesion && Date.parse(sesion.expiraEn) > Date.now() ? sesion : null;
  } catch {
    return null;
  }
}

/**
 * Guarda la sesión del médico y la cierra sola cuando vence el token.
 * El invitado no tiene sesión. La seguridad real está en la API: esto solo decide qué se muestra.
 */
export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [sesion, setSesion] = useState(leerGuardada);
  const [vencida, setVencida] = useState(false);

  const cerrar = useCallback((porVencimiento: boolean) => {
    sessionStorage.removeItem(LLAVE);
    setSesion(null);
    setVencida(porVencimiento);
  }, []);
  const salir = useCallback(() => cerrar(false), [cerrar]);
  const vencer = useCallback(() => cerrar(true), [cerrar]);

  const ingresar = useCallback(async (correo: string, clave: string) => {
    const nueva = await api.ingresar(correo, clave);
    sessionStorage.setItem(LLAVE, JSON.stringify(nueva));
    setVencida(false);
    setSesion(nueva);
  }, []);

  useEffect(() => {
    if (!sesion) return;
    const reloj = setTimeout(vencer, Math.max(0, Date.parse(sesion.expiraEn) - Date.now()));
    return () => clearTimeout(reloj);
  }, [sesion, vencer]);

  const valor = useMemo(
    () => ({ sesion, vencida, ingresar, salir, vencer }),
    [sesion, vencida, ingresar, salir, vencer],
  );
  return <Contexto value={valor}>{children}</Contexto>;
}

/** Sesión actual y acciones para ingresar, salir o darla por vencida. */
export function useSesion(): Valor {
  const valor = use(Contexto);
  if (!valor) throw new Error('useSesion necesita ProveedorSesion');
  return valor;
}
