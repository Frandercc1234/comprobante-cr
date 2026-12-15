# Revisión de diseño, accesibilidad y responsive (paso 15)

Fecha: 2026-12-14. Revisado contra `DESIGN.md` (manda sobre las skills) y `CLAUDE.md` §9 y §10.
Capturas: Chromium, escala 1, con los ejemplos sintéticos del proyecto. Se regeneran con `npm run capturas`.

Pendiente: **el visto bueno del autor** sobre estas capturas, que el paso 15 exige antes del paso 16.

## Capturas

| Archivo (`-375x812` y `-1440x900`) | Qué muestra |
|---|---|
| `validador-vacio` | `/` sin validar. |
| `validador-con-resultados` | `/` con el ejemplo «Factura con error de clave». |
| `validador-sin-errores` | `/` con la factura válida. |
| `validador-varios-errores-1440x900` | `/` con la factura válida alterada en tres puntos: cuatro anotaciones. |
| `validador-anotaciones-375x812` | La misma, desplazada a la lista numerada. |
| `reglas` | `/reglas`. |
| `regla-clave-fecha` y `regla-clave-fecha-ejemplo` | `/reglas/CLAVE-FECHA`, ficha y ejemplo. |
| `acerca` | `/acerca`. |

## DESIGN.md §3: prohibiciones

Revisadas en las cuatro rutas, mirando las imágenes y buscando en `src/`.

| N.º | Prohibición | Estado |
|---|---|---|
| 1 | Gradientes violeta, azul o arcoíris | Cumplida: no hay ningún gradiente. |
| 2 | Hero centrado con titular gigante y dos botones | Cumplida: título de 20 px alineado a la izquierda, sin botones. |
| 3 | Tres tarjetas con ícono | Cumplida: no hay tarjetas ni íconos. |
| 4 | Glassmorphism, blur, brillos | Cumplida. |
| 5 | Emojis | Cumplida. |
| 6 | Sombras grandes y `rounded-2xl` | Cumplida: una sola sombra leve en la hoja; radios de 2 a 4 px (el indicador de carga es un círculo). |
| 7 | Inter, Poppins o Montserrat | Cumplida: IBM Plex Sans y Mono, servidas localmente. |
| 8 | Textos de marketing vacíos | Cumplida. |
| 9 | Ilustraciones 3D, blobs, puntos | Cumplida. |
| 10 | Badges de «Nuevo», «Beta» o «IA» | Cumplida. |
| 11 | Contadores animados, testimonios, logos inventados | Cumplida. |
| 12 | Modo oscuro neón | Cumplida: no hay modo oscuro. |
| 13 | Íconos decorativos | Cumplida. |
| 14 | Animaciones al hacer scroll o parallax | Cumplida. |
| 15 | Landing antes de la herramienta | Cumplida: `/` es el validador. |

## DESIGN.md §10

1. **Lista de la §3:** cero incumplimientos (tabla anterior).
2. **Skills de diseño:** se pasaron `impeccable` (piso de calidad y pulido), `emil-design-eng` y `accessibility`.
   `design-taste-frontend` se leyó, pero no se aplicó ni se corrieron sus scripts: `docs/skills.md` la registra
   como descartada porque arma páginas con hero y fotos, contra `DESIGN.md`. El detector automático de
   `impeccable` no se corrió; la revisión fue visual.
3. **Capturas en 375×812 y 1440×900:** hechas.
4. **Prueba de la captura:** **no se hizo como está escrita.** No se puso la pantalla junto a dos SaaS genéricos
   reales; lo que sigue es un juicio propio. Con resultados se distingue a primera vista (hoja en mono con
   números de línea, barra y subrayado de corrector, trazo al margen, sello de borde doble). La pantalla vacía
   es la más parecida a una herramienta cualquiera: tres columnas, una caja blanca y un botón azul. `DESIGN.md`
   no pide nada más para ese estado; queda a criterio del autor.
5. **axe:** sin violaciones de ningún nivel en las cuatro rutas, una regla sin ejemplo y el 404, y en el
   validador con hallazgos, sin errores, obsoleto y con error, en 375×812 y 1440×900; además a 320 y 1024 px.

## Cambios hechos en este paso

Diseño:

- Anotaciones al margen **alineadas con su línea y unidas por un trazo** (escritorio), con raya fina bajo la
  línea marcada. El trazo se engrosa al pasar el cursor o enfocar (§2 y §7).
- En escritorio la hoja es el documento completo y se desplaza la página, no una caja de 560 px.
- Anotaciones **numeradas** en ambos tamaños (§6). Se quitó la barra de color a la izquierda de cada una.
- Términos del Anexo (`FechaEmision`, `TotalComprobante`) **en mono** (§9).
- Catálogo: cada regla muestra su **referencia al Anexo** (§2).
- Colores sueltos del editor pasados a variables (`--color-resaltado`, `--color-seleccion`).
- Móvil: el texto guía ya no se corta, enlace «Ver los ejemplos», la barra fija no tapa el pie, y el pie de las
  otras páginas ya no lleva el espacio de esa barra.

Accesibilidad:

- `scrollable-region-focusable` (grave): el contenido del editor ahora tiene `tabindex="0"`.
- `label-content-name-mismatch` (grave): el botón «L. 3» empieza su nombre accesible con «L. 3».
- «Validar», «Subir archivo» y los ejemplos usan `aria-disabled`: con `disabled` el teclado perdía el foco.
- El resultado anuncia las cantidades (el sello quedaba fuera de la región viva); el error ya no se anuncia dos veces.
- `/acerca` desbordaba 47 px a 320 px de ancho.
- Campos del catálogo con borde de más contraste.
- El 404 ya no lleva un rótulo suelto sobre el título.

Otros:

- Aviso de espera: «un minuto y medio». Se aparta de `CLAUDE.md` §9 a propósito (aprobado).
- Aviso al entrar en el validador (nota con filete de acento bajo la descripción): dice que el servidor gratuito se
  duerme, que la página lo despierta al cargar y que la primera validación puede tardar hasta un minuto y medio. Las
  capturas del validador y de `/acerca` se regeneraron. `/acerca` suma la sección «Tipografías» (enlaces subrayados a
  las licencias OFL) y menciona la petición de calentamiento.
- Tope de espera del cliente: de 70 s a **150 s**. El anterior era menor que los 80 s del arranque en frío medido.

## Lo que no se cumple del todo o queda a criterio del autor

- **§8, «nada más largo» que 200 ms:** las transiciones son de 150 ms, pero el indicador de carga gira con un
  periodo de 700 ms (es un bucle, no una transición) y el desfase de las anotaciones suma hasta 180 ms antes de
  sus 150 ms.
- **§6, grilla de 8 px:** márgenes, rellenos, separaciones y tamaños ya son múltiplos de 8. Quedan fuera, a
  propósito, los altos de línea de la escala tipográfica (18, 20, 28 y 36 px), bordes y contornos de 1 a 3 px,
  radios de 2 a 4 px, el desplazamiento del subrayado (3 y 4 px), los 4 px de la entrada de las anotaciones (§8
  los pide) y las medidas de lectura en `ch`.
- **§5, escala:** los términos en mono usan `0.93em`, fuera de la escala de 13/14/16/20/28. No se cambió.
- **Trazos:** si varios hallazgos están en líneas cercanas, las anotaciones bajan y sus trazos comparten el
  tramo vertical; se distinguen al pasar el cursor o enfocar.
- **Más de 100 hallazgos:** la lista va seguida, sin alineación ni trazo, y lo dice.
- **Hoja completa en escritorio:** un XML largo da una página larga, y el sello queda arriba. Si el primer
  hallazgo está lejos, se llega con «Ver el primer hallazgo».
- **Líneas largas del XML:** no se parten; se desplazan en horizontal.
- **Móvil, orden de foco:** corregido; ver «Ajustes posteriores».

## Ajustes posteriores al paso 15

- **Orden de Tab en móvil:** ejemplos y botones van en el DOM después de las anotaciones (antes del documento
  en escritorio). El documento no se desmonta al cruzar 1024 px; si el foco estaba en esa columna, se pierde.
- **Colores:** solo los nueve de la tabla de §4; no se agregó ninguno. Se quitaron `--color-acento-oscuro` (el
  botón principal pasa a tinta al pasar el cursor), `--color-corrector-fondo` y `--color-ok-fondo` (líneas que
  cambian: barra de color sobre papel), `--color-resaltado` (línea activa en `--color-linea`, con el gris de la
  sintaxis pasado a tinta para mantener AA), `--color-seleccion` (selección en acento con texto hoja), las
  mezclas al 40 % bajo las líneas marcadas, las opacidades de los botones deshabilitados y la sombra en `rgba`.
  `tests/unit/colores.test.ts` lo vigila.
- **Indicador de carga:** con `prefers-reduced-motion` no gira (ya era así); ahora lo comprueba `carga.spec.ts`.
- **Firefox y WebKit:** son proyectos de Playwright. Firefox mostró un desborde real a 320 px en el encabezado,
  corregido. En Firefox no se corre axe sobre el validador con resultado porque el proceso de la página se cae
  (causa sin determinar). En WebKit las pruebas quitan `upgrade-insecure-requests` porque el sitio de prueba es
  `http://localhost`.

## Sin verificar

- Ningún lector de pantalla real (NVDA, VoiceOver).
- Ni Safari en macOS o iOS (WebKit se probó en Windows) ni un teléfono físico. Capturas solo en Chromium.
- axe en Firefox sobre el validador con resultado.
- Zoom del navegador: se probó el reflujo a 320 px, no el zoom en sí.
- El arranque en frío de Render no se reprodujo aquí; el aviso se prueba con una respuesta demorada.
