# ADR 0001: Descarga de los esquemas de Hacienda en el primer uso

- Estado: reemplazada por [ADR 0002](0002-xsd-vigentes-desde-hacienda-go-cr.md)
- Fecha: 2026-12-02
- Decidió: el autor, tras el paso 0

## Contexto

El blueprint preveía copiar los XSD 4.4 a `core/src/main/resources/xsd/4.4/` si las condiciones de uso lo permitían. El paso 0 encontró que no está claro: la Directriz DM-009-2021 de Hacienda (art. 7) restringe el uso de sus contenidos y no concede licencias, mientras que el art. 75 de la Ley 6683 permite reproducir actos públicos. Detalle en [docs/fuentes.md](../fuentes.md#condiciones-de-uso).

## Decisión

1. **El repositorio no incluye XSD ni PDF de Hacienda.** `.gitignore` no lo impide por sí solo; es una regla de revisión.
2. **`core` descarga los XSD en el primer uso** desde las URL oficiales de `docs/fuentes.md` a `~/.comprobante-cr/xsd/` y verifica cada archivo contra su SHA-256 antes de usarlo. Un archivo ya presente en la caché también se verifica.
   - Si la descarga falla o el hash no coincide, la validación termina con un **error explícito** que dice qué archivo, qué URL, el hash esperado y el obtenido. **Nunca** se valida con otro esquema ni se sigue en silencio.
   - Los hashes esperados viven en un recurso de `core` (paso 3). Una prueba compara ese recurso con la tabla de `docs/fuentes.md` para que no se desincronicen.
   - El esquema `xmldsig-core-schema.xsd` del W3C se trata igual (URL y hash en `fuentes.md`).
3. **CI (GitHub Actions):** los XSD se descargan una vez y se guardan en la caché de Actions con una llave derivada de los SHA-256 esperados. Si un archivo descargado no coincide con su hash, la CI falla.
4. **Dockerfile de la API:** los XSD se descargan y verifican durante el build de la imagen. La imagen no se publica en ningún registro; Render la construye desde el repo.
5. **Textos propios:** ningún texto del Anexo se copia en `mensajes_es.properties`, la documentación ni la web. Solo se cita la nota o sección.

## Consecuencias

- La primera validación necesita red; sin red y sin caché, `core` falla con un mensaje claro.
- Si Hacienda cambia un XSD, la verificación de hash falla. Es el comportamiento buscado: obliga a revisar el cambio, actualizar `fuentes.md` y, si corresponde, publicar un conjunto de reglas nuevo.
- La verificación del paso 0 se cumple con la prueba del descargador en el paso 3, no con `sha256sum` sobre archivos del repo.
- Las pruebas que validan contra XSD (pasos 3 y siguientes) dependen de la caché local o de la descarga. La CI resuelve esto con su caché.
- **Riesgo para el paso 3:** el 2026-12-02, `www.hacienda.go.cr` respondió HTTP 400 a algunas descargas de forma inconsistente: el mismo User-Agent recibió 200 en un intento y 400 en otro, y `Java-http-client/21` recibió 400 en las pruebas hechas. El CDN (`cdn.comprobanteselectronicos.go.cr`) respondió 200. El descargador debe probarse con el `HttpClient` de Java antes de cerrar el paso 3 y, ante un 400, mostrar el código HTTP y la URL en el error explícito.
