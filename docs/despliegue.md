# Despliegue

Estado al 2026-12-15. Los valores son los de producción; no hay secretos en este archivo.

| Pieza | Dónde | URL |
|---|---|---|
| API | Render, plan Free, Docker, región Oregon | https://comprobante-cr-api.onrender.com |
| Web | Vercel, plan Hobby, Next.js, región iad1 | https://comprobante-cr.vercel.app |

## API (Render)

- Dockerfile `api/Dockerfile`, contexto `.`, rama `main`, health `/actuator/health`.
- Variables: `CORS_ORIGINS=https://comprobante-cr.vercel.app,http://localhost:3000`, `LIMITE_POR_MINUTO=30`,
  `TAMANO_MAXIMO_BYTES=1048576`, `JAVA_TOOL_OPTIONS=-Xmx320m -XX:+UseSerialGC`.
- Auto-deploy en cada commit a `main`: cada push redespliega la API. Los XSD se descargan de Hacienda y se verifican
  con SHA-256 durante el build de la imagen.
- Arranque en frío tras inactividad: unos 80 s hasta responder el health y unos 4 s la primera validación
  (medido el 2026-12-14 después de 22 min sin uso).

## Web (Vercel)

- Proyecto `comprobante-cr`, directorio raíz `web`, Node 24.x, producción desde `main`.
- Variable `NEXT_PUBLIC_API_URL=https://comprobante-cr-api.onrender.com` (producción y vista previa).
- Vercel no ejecuta Maven: usa `web/src/data` y `web/public/ejemplos` commiteados. La CI comprueba que estén al día.
- Protección de despliegues: la de Vercel (inicio de sesión) solo se aplica a las vistas previas; la URL de producción
  es pública.

## Comprobaciones hechas el 2026-12-15

- La web pública carga `/`, `/reglas`, `/reglas/CLAVE-FECHA` y `/acerca` (200) con las cabeceras de seguridad y una CSP
  cuyo `connect-src` solo permite la API de Render.
- De punta a punta: en la web pública, "Factura con error de clave" → Validar → hallazgo `CLAVE-FECHA` en la línea 3.
- CORS: la API devuelve `access-control-allow-origin` para el origen de Vercel.
- Límite de uso por visitante: desde una IP se agotaron los 30 por minuto (30 × 200, luego 429 con `Retry-After`) y,
  mientras esa IP seguía limitada, una petición desde otra IP recibió 200. Cada visitante tiene su propio contador.
