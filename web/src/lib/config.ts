/** Origen de la API. Se lee al compilar (NEXT_PUBLIC_*) y la CSP usa el mismo valor. */
export function urlApi(): string | null {
  const valor = process.env.NEXT_PUBLIC_API_URL?.trim();
  if (valor) return valor.replace(/\/+$/, "");
  return process.env.NODE_ENV === "production" ? null : "http://localhost:8080";
}

/** Tope del XML en el navegador, igual al de la API (1 MiB). */
export const TOPE_BYTES = 1_048_576;

/** Pasado este tiempo se avisa que el servidor puede estar despertando (plan free de Render). */
export const MS_AVISO_DESPERTANDO = 3_000;

/**
 * Tope de espera de una validacion. El arranque en frio medido en Render free es de 80 s y la API corta la
 * validacion a los 5 s (mas la cola): 150 s dejan margen de sobra.
 */
export const MS_TOPE_SOLICITUD = 150_000;
