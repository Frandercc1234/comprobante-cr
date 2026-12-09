# ADR 0002: XSD vigentes desde www.hacienda.go.cr, con caché y directorio manual

- Estado: aceptada
- Fecha: 2026-12-02
- Decidió: el autor
- Reemplaza a: [ADR 0001](0001-descarga-de-esquemas-en-primer-uso.md)

## Contexto

El ADR 0001 decidió no redistribuir los documentos de Hacienda y descargar los XSD en el primer uso. Esa parte se mantiene. Lo que cambia es de dónde se descargan:

- El autor pidió primero usar solo el CDN `cdn.comprobanteselectronicos.go.cr`. Al revisarlo, los XSD del CDN resultaron ser de 07/10/2025 y no incluyen los cambios de la bitácora del 22/04/2026 (detalle en [fuentes.md](../fuentes.md#de-dónde-se-descargan-los-xsd)). Validar con ellos rechazaría comprobantes que hoy son válidos.
- Los XSD vigentes solo están en `www.hacienda.go.cr/docs/`, que es lo que enlaza la OVi de TRIBU-CR.
- Ese servidor responde HTTP 400 a ciertos clientes. En las pruebas del 2026-12-02 rechazó siempre el User-Agent por defecto de Java y uno de navegador, y aceptó siempre un User-Agent que identifica al proyecto con una URL de contacto.

## Decisión

1. **El repositorio no incluye ningún XSD ni PDF de Hacienda.** Se mantiene del ADR 0001.
2. **Fuentes:**
   - Los cuatro XSD (01 a 04) se descargan de las URLs de `www.hacienda.go.cr/docs/` de `docs/fuentes.md`.
   - El esquema `xmldsig-core-schema.xsd` se descarga del W3C.
   - El PDF de la política de firma sigue en el CDN; su hash se fija en `PoliticaFirma` (paso 10), y la firma no lo descarga en tiempo de ejecución.
3. **Primer uso y caché:** `core` descarga cada archivo solo si no está en la caché, y verifica el SHA-256 tanto al descargar como al leer de la caché. La caché es `~/.comprobante-cr/xsd/<sha256>/<nombre>`: el hash esperado forma parte de la ruta, así que un XSD nuevo con el mismo nombre no choca con el viejo. Si no se puede escribir la caché (home sin permisos), se usan igual los bytes ya verificados en memoria. Un archivo en la caché con hash incorrecto es error explícito y no se sobrescribe.
4. **Cliente HTTP:** `java.net.http.HttpClient` del JDK, sin dependencias nuevas. User-Agent `comprobante-cr/<versión> (+https://github.com/Frandercc1234/comprobante-cr)`. Ante un error HTTP o de red, reintenta con espera creciente (cantidad y espera fijas en el código, con prueba). Se prueba varias veces contra el servidor real antes de cerrar el paso 3.
5. **Directorio manual:** se puede indicar un directorio con los XSD descargados a mano: `--xsd-dir <dir>` en la CLI y una propiedad equivalente en `core` (nombre definido en el paso 3). Los archivos de ese directorio también se verifican por SHA-256. Si se indica el directorio, no se descarga nada.
6. **Conjuntos de reglas:** cada conjunto (por ejemplo `4.4-2026-04`) declara los SHA-256 de los XSD con los que se valida. Una prueba compara esos hashes con la tabla de `docs/fuentes.md`.
7. **Errores explícitos:** si la descarga falla después de los reintentos, o un hash no coincide (descarga, caché o directorio manual), la validación termina con un error que dice qué archivo, qué URL o ruta, el código HTTP si lo hubo y el hash esperado y el obtenido. **Nunca** se valida con otro esquema ni se sigue en silencio.
8. **CI y Docker:** como en el ADR 0001. La CI descarga una vez, guarda en la caché de Actions con los SHA-256 como llave y falla si un hash difiere. El Dockerfile de la API descarga y verifica durante el build; la imagen no se publica.
9. **Textos propios:** sin cambios respecto del ADR 0001.
10. **XSD 1.1:** si el validador del JDK no acepta los XSD por `vc:minVersion="1.1"`, el paso 3 se detiene y se consulta al autor antes de agregar una dependencia.

## Consecuencias

- La validación depende de un servidor que filtra clientes con un criterio no documentado. Si deja de aceptar el User-Agent del proyecto, el directorio manual permite seguir validando.
- Cuando Hacienda publique XSD nuevos, el hash dejará de coincidir y la descarga fallará con un error claro. Corresponde revisar el cambio, actualizar `fuentes.md` y crear un conjunto de reglas nuevo.
- Las URLs del CDN quedan documentadas solo como referencia de que están desactualizadas.

## Notas de implementación (paso 3)

- **Esquema de firma del W3C:** su DOCTYPE declara un DTD externo (`XMLSchema.dtd`) que `ACCESS_EXTERNAL_DTD=""` no deja cargar. El `LSResourceResolver` lo responde vacío, identificado por su public id exacto; el subconjunto interno del archivo se sigue procesando y ningún otro recurso se resuelve (red, archivos locales ni URLs relativas). Las protecciones no se relajan y los 4 XSD de Hacienda compilan en el JDK 21 aunque declaren `vc:minVersion="1.1"`, porque no usan construcciones de XSD 1.1.
- **CI:** el job `java` restaura la caché de Actions con una llave derivada de `core/src/main/resources/xsd/conjunto-*.properties` (ahí están los SHA-256), sin `restore-keys`. La prueba que descarga los 5 archivos reales (`@Tag("descarga-real")`) no corre en cada PR; la ejecuta un job semanal y manual: `mvn -B -pl core test -Dgroups=descarga-real -Dgrupos.excluidos=ninguno`.
- **Profundidad:** la lectura rechaza más de 64 niveles de elementos (un comprobante real no pasa de unos 15), para que un XML muy anidado no agote la pila ni vuelva cuadrática la lectura.
- **Pendiente:** el Dockerfile de la API (paso 12) debe llenar la caché durante el build, porque el usuario sin privilegios puede no tener home escribible. En la API, `EsquemaNoDisponibleException` se responde como 503 y su origen (ruta absoluta) no va al `detail` del problem+json. Resuelto en el paso 12 ([ADR 0005](0005-api-rest.md)): la imagen descarga y verifica los XSD al construirse y la API los lee de `/app/xsd`.
