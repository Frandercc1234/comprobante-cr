# Despliegue

Estado al 2026-12-15. Los valores son los de producción; no hay secretos en este archivo.

| Pieza | Dónde | URL |
|---|---|---|
| API | Render, plan Free, Docker, región Oregon | https://comprobante-cr-api.onrender.com |
| Web | Vercel, plan Hobby, Next.js, región iad1 | https://comprobante-cr.vercel.app |

## API (Render)

- Dockerfile `api/Dockerfile`, contexto `.`, rama `main`, health `/actuator/health`.
- Variables: `CORS_ORIGINS=https://comprobante-cr.vercel.app,http://localhost:3000`, `LIMITE_POR_MINUTO=30`,
  `TAMANO_MAXIMO_BYTES=1048576`.
- Memoria de la JVM: no se define en Render. La imagen trae `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=62
  -XX:+UseSerialGC -Xlog:gc+init` (318 MB de heap con los 512 MB del plan, leído en el log de arranque de Render el 2026-12-15). Si se define en Render, reemplaza la de la imagen.
  La CI arranca la imagen sin opciones propias, con 300 MB, y comprueba que no se reinicie ni la mate el sistema.
- Auto-deploy en cada commit a `main`, salvo que todos los archivos cambiados estén en las rutas ignoradas
  (Settings → Build Filters): `bench/**`, `cli/**`, `docs/**`, `web/**`, `.github/**`, `graphify-out/**` y `*.md`
  (los de la raíz). Ninguna entra en la imagen (ver `.dockerignore`), salvo los `pom.xml` de `cli` y `bench`: un
  cambio que solo toque esos POM se despliega a mano (Manual Deploy) si hiciera falta.
- Los XSD se descargan de Hacienda y se verifican con SHA-256 durante el build de la imagen.
- Arranque en frío tras inactividad: unos 80 s hasta responder el health y unos 4 s la primera validación
  (medido el 2026-12-14 después de 22 min sin uso).

## Web (Vercel)

- Proyecto `comprobante-cr`, directorio raíz `web`, Node 24.x, producción desde `main`.
- Variable `NEXT_PUBLIC_API_URL=https://comprobante-cr-api.onrender.com` (producción y vista previa).
- "Ignored Build Step": `git diff --quiet ${VERCEL_GIT_PREVIOUS_SHA:-HEAD^} HEAD -- .`, que corre dentro de `web/`.
  Si nada cambió en `web/` desde el último despliegue, Vercel no construye. Si no puede comparar, construye.
- Calentamiento: al cargar cualquier página, el navegador envía un `GET /actuator/health` a la API, sin datos ni
  cookies, para despertarla. No cuenta contra el límite de uso.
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

## Limitaciones conocidas

- **Las vistas previas de Vercel no sirven para probar contra la API de Render.** El origen de cada vista previa no está en `CORS_ORIGINS`, por lo que el navegador bloquea sus peticiones a la API (CORS). Además, las vistas previas están protegidas con el inicio de sesión de Vercel. Para probar contra la API, use la URL de producción o `http://localhost:3000`.
- **Safari y WebKit sobre `http://localhost` ven el sitio compilado sin estilos ni JavaScript.** La CSP lleva `upgrade-insecure-requests`, así que WebKit sube a https las peticiones de recursos a `localhost`, que no responde por https; esto pasa con el sitio compilado (`next start`). En producción, que va por https, no afecta. Las pruebas de Playwright quitan esa directiva solo en WebKit.
- **axe-core hace caer ("Page crashed") a Firefox de Playwright en el validador con resultado.** La causa no se determinó. Esa comprobación se omite solo en Firefox y sigue corriendo en Chromium y WebKit.
