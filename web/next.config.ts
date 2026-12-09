import type { NextConfig } from "next";

/**
 * Origen de la API (NEXT_PUBLIC_API_URL). Se valida al cargar la configuracion: un valor mal puesto
 * romperia la CSP sin avisar. Falla si no es http/https, trae usuario o clave, o trae ruta, consulta o fragmento.
 *
 * Si la variable falta se usa http://localhost:8080 con un aviso en consola (builds locales y de CI).
 * CUIDADO: ese valor queda horneado en el JavaScript del cliente y en la CSP. Por eso, si falta en un
 * despliegue (Vercel define VERCEL), el build falla en lugar de publicar un sitio que apunta a localhost.
 * En cualquier otro despliegue real hay que definir la variable (ver .env.example).
 */
function origenApi(): string {
  const valor = process.env.NEXT_PUBLIC_API_URL?.trim();
  if (!valor) {
    if (process.env.VERCEL) {
      throw new Error("NEXT_PUBLIC_API_URL es obligatoria al desplegar en Vercel (ejemplo: https://mi-api.onrender.com).");
    }
    console.warn("[web] NEXT_PUBLIC_API_URL no esta definida: se usa http://localhost:8080. No despliegue asi.");
    return "http://localhost:8080";
  }
  let url: URL;
  try {
    url = new URL(valor);
  } catch {
    throw new Error("NEXT_PUBLIC_API_URL no es una URL valida.");
  }
  if (url.protocol !== "http:" && url.protocol !== "https:") {
    throw new Error("NEXT_PUBLIC_API_URL debe usar http o https.");
  }
  if (url.username || url.password) {
    throw new Error("NEXT_PUBLIC_API_URL no puede traer usuario ni clave.");
  }
  if ((url.pathname !== "/" && url.pathname !== "") || url.search || url.hash) {
    throw new Error("NEXT_PUBLIC_API_URL debe ser solo el origen, sin ruta, consulta ni fragmento.");
  }
  return url.origin;
}

const desarrollo = process.env.NODE_ENV === "development";
const api = origenApi();

/**
 * Content-Security-Policy estatica (CLAUDE.md, seccion 7), la misma para todas las rutas.
 *
 * No usa nonce a proposito: un nonce por solicitud obliga a renderizar cada pagina en el servidor
 * (nada estatico), y el paso 14 necesita generar /reglas/[id] estatico para Vercel. El costo: script-src y
 * style-src llevan 'unsafe-inline' (Next inyecta scripts y estilos en linea), asi que la CSP NO frena
 * una inyeccion de script en linea si algun dia hubiera una. Lo que si frena: scripts y estilos de
 * otros origenes, conexiones a otros origenes (el XML solo puede salir hacia la API configurada),
 * plugins, <base> ajeno, formularios hacia fuera y que otro sitio enmarque esta pagina. La defensa contra XSS
 * es no usar nunca HTML crudo: los valores del XML se muestran como texto.
 *
 * Solo en desarrollo se agrega 'unsafe-eval' (React lo usa para reconstruir pilas de errores).
 */
const csp = [
  "default-src 'self'",
  `script-src 'self' 'unsafe-inline'${desarrollo ? " 'unsafe-eval'" : ""}`,
  "style-src 'self' 'unsafe-inline'",
  "img-src 'self' data:",
  "font-src 'self'",
  `connect-src 'self' ${api}`,
  "object-src 'none'",
  "base-uri 'self'",
  "form-action 'self'",
  "frame-ancestors 'none'",
  ...(desarrollo ? [] : ["upgrade-insecure-requests"]),
].join("; ");

const cabeceras = [
  { key: "Content-Security-Policy", value: csp },
  { key: "X-Content-Type-Options", value: "nosniff" },
  { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
  { key: "X-Frame-Options", value: "DENY" },
  { key: "Permissions-Policy", value: "camera=(), microphone=(), geolocation=(), payment=(), usb=()" },
];

const config: NextConfig = {
  // El cliente recibe el mismo valor ya validado (o el de localhost por defecto) que usa la CSP.
  env: { NEXT_PUBLIC_API_URL: api },
  poweredByHeader: false,
  reactStrictMode: true,
  // `next dev` genera un AGENTS.md si no se desactiva; este proyecto ya tiene su CLAUDE.md.
  agentRules: false,
  experimental: { agentUpgrade: false },
  async headers() {
    // Todas las rutas: paginas, 404, estaticos de /_next y archivos de public.
    return [{ source: "/:path*", headers: cabeceras }];
  },
};

export default config;
