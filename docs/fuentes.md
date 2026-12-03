# Fuentes oficiales

Documentos del Ministerio de Hacienda de Costa Rica que usa este proyecto, con su hash para detectar cambios. **Ninguno se copia al repositorio** (ver "Condiciones de uso" y [ADR 0002](adr/0002-xsd-vigentes-desde-hacienda-go-cr.md), que reemplaza al [ADR 0001](adr/0001-descarga-de-esquemas-en-primer-uso.md)).

Fecha de consulta de todo este documento: **2026-12-02**.

## Dónde se publican

Portal público de la Oficina Virtual (OVi) de TRIBU-CR: `https://ovitribucr.hacienda.go.cr/comprobantes-electronicos`, sección "Anexos y Estructuras", columna "Estructuras XML y Anexos Versión 4.4". Los enlaces de esa sección apuntan a `https://www.hacienda.go.cr/docs/`.

El aviso oficial de la última actualización ("Actualización de los Anexos y Estructuras versión 4.4 y validación de comprobantes electrónicos") remite a esa misma sección.

## Versión vigente

- Anexos y Estructuras **4.4**, con **bitácora de ajustes al 22/04/2026** (la más reciente dentro del documento). Obligatoria desde el 01/11/2026, según el aviso oficial.
- El PDF del Anexo tiene `Last-Modified` 13/05/2026. La publicación no trae una bitácora nueva: el último bloque de cambios sigue siendo el del 22/04/2026.
- Los cuatro XSD usados tienen `Last-Modified` 22/04/2026, la misma fecha de la bitácora.
- **Id del conjunto de reglas: `4.4-2026-04`**, derivado de la bitácora del 22/04/2026. Reemplaza al `4.4-2026-05` que el blueprint usaba como ejemplo. Este conjunto apunta a los SHA-256 de los cuatro XSD de la tabla siguiente.

## De dónde se descargan los XSD

`core` descarga los XSD vigentes de las URLs de `www.hacienda.go.cr/docs/` de la tabla, que son las que enlaza la OVi (ver [ADR 0002](adr/0002-xsd-vigentes-desde-hacienda-go-cr.md)).

**El CDN no tiene la versión vigente.** En `https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.4/` se publican `FacturaElectronica.xsd`, `NotaDebitoElectronica.xsd`, `NotaCreditoElectronica.xsd` y `TiqueteElectronico.xsd` con `Last-Modified` 07/10/2025 y hashes distintos. Comparados con los vigentes, les falta lo de la bitácora del 22/04/2026: el `ClaveType` exige solo dígitos (`\d{50}`) en vez de `[a-zA-Z0-9]{50}`, y faltan los códigos de referencia 13 a 16 y los tipos de documento de referencia 19 y 20. No se usan.

**Acceso desde Java (2026-12-02).** `www.hacienda.go.cr` respondió HTTP 400 a todas las peticiones del `HttpClient` de Java 21 con User-Agent por defecto, con un User-Agent de navegador y con `comprobante-cr/0.1` a secas, por HTTP/2 y por HTTP/1.1 (34 intentos). Con `comprobante-cr/0.1 (+https://github.com/Frandercc1234/comprobante-cr)` respondió 200 con el hash correcto en los 22 intentos hechos sobre los cuatro XSD. El criterio del servidor no está documentado y puede cambiar.

## Documentos

SHA-256 en hexadecimal sobre los bytes descargados.

| Documento | URL | Fecha del documento | Last-Modified (HTTP) | Bytes | SHA-256 |
|---|---|---|---|---|---|
| XSD Factura Electrónica (01) | `https://www.hacienda.go.cr/docs/FacturaElectronica_V4.4.xsd` | v4.4, bitácora 22/04/2026 | 2026-04-22 21:01:06 GMT | 119689 | `926ba81325bc21102755bd8e4e570a63caaca086e680a877c3a6d15d6ee8a62f` |
| XSD Nota de Débito Electrónica (02) | `https://www.hacienda.go.cr/docs/NotaDebitoElectronica_V4.4.xsd` | v4.4, bitácora 22/04/2026 | 2026-04-22 17:11:58 GMT | 123029 | `3709389ccc434fb1ef4571079b1a628654fa04f07c1f3f1044b2416ba12eb7ff` |
| XSD Nota de Crédito Electrónica (03) | `https://www.hacienda.go.cr/docs/NotaCreditoElectronica_V4.4.xsd` | v4.4, bitácora 22/04/2026 | 2026-04-22 17:15:30 GMT | 123011 | `b7ed3347c5599e78e5683d9ae83842695ab9497e173df9cd3be8d77c0851f556` |
| XSD Tiquete Electrónico (04) | `https://www.hacienda.go.cr/docs/TiqueteElectronico_V4.4.xsd` | v4.4, bitácora 22/04/2026 | 2026-04-22 17:11:58 GMT | 117940 | `d7783baf818f316596d0b58b17481be689595982a248d98102d707f72967ae6e` |
| Anexos y Estructuras 4.4 (PDF, 99 págs.) | `https://www.hacienda.go.cr/docs/ANEXOS_Y_ESTRUCTURAS_V4.4.pdf` | Portada nov. 2024; bitácora al 22/04/2026 | 2026-05-13 15:26:07 GMT | 1243035 | `6e093226b29b38c5c8de825f70c1b1cb8ed81e2f4a6eb0b3ff52708fc1eb2769` |
| Resolución MH-DGT-RES-0027-2024 (disposiciones técnicas), enlace de la OVi | `https://www.hacienda.go.cr/docs/ResolucionGeneralsobredisposicionestecnicascomprobanteselectronicospara.pdf` | 13/11/2024 | 2025-07-04 21:08:54 GMT | 163479 | `0d6c629f5c5639e23c3ae5905dace1e158cb5806822c003de787a6ec3321d21f` |
| Política de firma XAdES-EPES (la misma resolución, en el CDN) | `https://cdn.comprobanteselectronicos.go.cr/xml-schemas/Resoluci%C3%B3n_General_sobre_disposiciones_t%C3%A9cnicas_comprobantes_electr%C3%B3nicos_para_efectos_tributarios.pdf` | 13/11/2024 | 2025-01-08 21:29:12 GMT | 163479 | `0d6c629f5c5639e23c3ae5905dace1e158cb5806822c003de787a6ec3321d21f` |
| Aviso de actualización 4.4 (PDF) | `https://www.hacienda.go.cr/docs/ActualizacionAnexosyEstructurasVersion4.4CEv2.pdf` | abril 2026 | 2026-04-21 20:37:14 GMT | 206986 | `f6b8b2272507966bda88b7e88016fdd06919740d7693288daebe24c5f03b5c66` |

### Esquema importado por los XSD

Los cuatro XSD importan el namespace `http://www.w3.org/2000/09/xmldsig#` con `schemaLocation="../../xmldsig-core-schema.xsd"`. Esa ruta relativa no existe en los servidores de Hacienda (404 en `www.hacienda.go.cr`, 403 en el CDN). Se usa el esquema publicado por el W3C, resuelto con un `LSResourceResolver` en el paso 3:

| Documento | URL | Bytes | SHA-256 |
|---|---|---|---|
| XML Signature Core Schema (W3C) | `https://www.w3.org/TR/xmldsig-core/xmldsig-core-schema.xsd` | 10292 | `d102ad3df7664c307e0c2c776ba4a90513b1969974d8a940bae1a77f9f21e15d` |

## Política de firma

Ubicada en el **Anexo 2** de Anexos y Estructuras 4.4 ("Mecanismo de seguridad para la autenticación e integridad...", pág. 84), que exige firma XAdES-EPES enveloped y remite a la URL de la política en el CDN.

- **Identificador de la política** (`xades:SigPolicyId/xades:Identifier`): la URL del CDN de la tabla anterior.
- **Hash de la política** (`xades:SigPolicyHash`): SHA-256 del PDF, en base64 `DWxin1xWOeI8OuWQXazh4VjLWAaCLAA954em7DMh0h8=`.
- Verificado el 2026-12-02: el SHA-256 del PDF descargado del CDN da exactamente ese valor, igual al del ejemplo de firma del Anexo 2. Además es byte a byte el mismo archivo que la OVi enlaza como "Resolución Comprobantes.pdf".
- Riesgo: si Hacienda reemplaza ese PDF, el hash de la política cambia. `PoliticaFirma` (paso 10) guarda el valor fijo y cita este documento.

## Notas técnicas

- Los XSD declaran `vc:minVersion="1.1"`, pero no usan ninguna construcción de XSD 1.1 (`xs:assert`, `xs:alternative`, `xs:openContent`, `xs:override`). Se espera que el validador XSD 1.0 del JDK los acepte; se confirma en el paso 3.
- Cada XSD define un `targetNamespace` bajo `https://cdn.comprobanteselectronicos.go.cr/xml-schemas/v4.4/` (`facturaElectronica`, `notaDebitoElectronica`, `notaCreditoElectronica`, `tiqueteElectronico`).

## Condiciones de uso

### Lo que se encontró

- **Directriz N° DM-009-2021 del Ministerio de Hacienda** ("Política de privacidad de los sitios web y aplicaciones", `https://www.hacienda.go.cr/docs/PoliticadePrivacidadDirectrizN.DM-009-2021.pdf`). Su artículo 7 (Propiedad Intelectual) declara protegidos por derechos de autor los contenidos que el Ministerio publica en su sitio, prohíbe usarlos para crear o promocionar servicios privados o con fines de lucro, y aclara que el Ministerio no concede licencia de uso de ningún tipo. Remite a la Ley 6683.
- **Ley 6683, Ley sobre Derechos de Autor y Derechos Conexos, artículo 75.** Permite a cualquiera reproducir libremente leyes, decretos, reglamentos y demás actos públicos, siempre que se respete la edición oficial.
- El Anexo 4.4 se publica en SINALEVI como anexo de la resolución MH-DGT-RES-0027-2024, que es un acto público. Si el Anexo y sus XSD se consideran parte de esa resolución, el artículo 75 permitiría reproducirlos. Esa es una interpretación legal que el proyecto no da por resuelta.
- La licencia del proyecto (Apache-2.0) permite uso comercial de terceros, lo que choca con la restricción del artículo 7 de la directriz si se redistribuyeran los documentos.

### Decisión

Se elige **no redistribuir** ningún documento de Hacienda y **descargarlos en el primer uso** desde la URL oficial, verificando el SHA-256 de este documento. Así el proyecto funciona sin depender de cómo se interprete la relación entre la directriz y el artículo 75. Detalle en [ADR 0001](adr/0001-descarga-de-esquemas-en-primer-uso.md).

Además, ningún texto del Anexo se copia en `mensajes_es.properties`, la documentación ni la web. Los mensajes de las reglas se redactan con palabras propias y solo citan la nota o sección del Anexo.
