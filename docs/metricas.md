# Métricas

Medidas con JMH sobre el validador completo (lectura, XSD, reglas de negocio y verificación de firma). Medición del 2026-12-15. Los números cambian con la máquina: estos son los de una portátil de gama media, no una promesa.

## Tiempo de validación

Una factura sintética firmada, con la configuración por defecto de `Validador.porDefecto()`. Tiempos en milisegundos por validación, con la JVM ya calentada y los XSD ya cargados.

| Líneas de detalle | p50 | p95 | Promedio (± error 99 %) |
|---:|---:|---:|---:|
| 1 | 1,76 ms | 2,79 ms | 1,77 ± 0,17 ms |
| 50 | 5,96 ms | 7,83 ms | 6,17 ± 0,21 ms |
| 500 | 51,3 ms | 62,2 ms | 57,9 ± 12,3 ms |

Notas:

- p50 y p95 salen del modo `SampleTime` de JMH (31 826, 9 514 y 1 145 muestras para 1, 50 y 500 líneas). El promedio sale del modo `AverageTime`; su error es el intervalo de confianza de 99 % que informa JMH sobre 20 iteraciones.
- El promedio de 500 líneas es el menos estable (el error es de 21 %): una de las dos JVM tuvo iteraciones más lentas. El modo `SampleTime` dio un promedio de 53,0 ± 0,7 ms. Para ese tamaño, tome p50 y p95 como orden de magnitud.
- La cola es larga: con 1 línea el p99 es 3,6 ms y el máximo de la corrida, 84 ms (no se investigó la causa; en una portátil sin aislar procesos de fondo puede ser el GC o el sistema).

## Primera validación (JVM nueva)

Cinco corridas de una JVM nueva que valida una factura de 1 línea dos veces seguidas (`PrimeraValidacion`).

| | Mediana | Rango |
|---|---:|---:|
| Primera validación | 287 ms | 268 a 313 ms |
| Segunda validación | 21 ms | 20 a 23 ms |

Incluye leer desde la caché local y compilar el XSD de factura junto con el de `xmldsig` que importa (el cargador compila cada tipo la primera vez que se usa, no los cuatro de una vez) y ejecutar clases sin calentar. El XML ya estaba generado y firmado antes de medir, por lo que parte de Santuario (la librería de firma) ya estaba cargada. En la API en Render, el arranque de la JVM y el despertar del servicio se suman a esto.

## Cantidades

| Dato | Valor | Cómo se contó |
|---|---:|---|
| Reglas del conjunto `4.4-2026-04` | 42 | Entradas de `core/target/reglas.json`, generado por `ExportadorCatalogo` a partir del catálogo real del código. |
| Comprobantes sintéticos de prueba | 43 | XML de `core/src/test/resources/casos/`: 4 válidos y 39 inválidos (uno por regla, salvo las tres `FIRMA-*`, que tienen pruebas propias). |
| Métodos de prueba en Java | 427 | Anotaciones `@Test`, `@ParameterizedTest` y `@RepeatedTest` en `core` (331), `cli` (26) y `api` (70). Un método parametrizado cuenta una vez, aunque se ejecute varias. |
| Pruebas ejecutadas por `mvn -B verify` | 1 002 | Suma de «Tests run» de Surefire (core 827, cli 49, api 126), con los métodos parametrizados expandidos (2026-12-15). |

El sitio (`/acerca`) muestra estas cifras: las cantidades se calculan en `web/scripts/copiar-datos.mjs` y los tiempos se copian de `bench/resultados.json`.

## Máquina y entorno

| | |
|---|---|
| CPU | AMD Ryzen 5 4500U, 6 núcleos, 6 hilos |
| Memoria | 7,4 GB |
| Sistema operativo | Windows 11 Home, 10.0.26300 |
| JDK | Eclipse Temurin 21.0.13+9 LTS |
| JMH | 1.37 |

La máquina estaba en uso normal (portátil, sin aislar procesos de fondo). Con otra carga los tiempos varían.

## Metodología

- Un solo `@State` por tamaño: el XML se genera con `GeneradorComprobantes` (semilla fija), se firma con un certificado ficticio y desechable (`FirmaDePrueba`) y se valida una vez en `@Setup`. Si esa validación trae un ERROR, el benchmark falla, para no medir el camino de error.
- Se valida con `Validador.porDefecto()`, es decir, con firma exigida, igual que las pruebas del proyecto.
- Por tamaño: 2 forks, 5 iteraciones de calentamiento de 2 s y 10 de medición de 3 s, en modos `SampleTime` y `AverageTime`, salida en milisegundos.
- Los XSD se leen de `~/.comprobante-cr/xsd/`, donde el cargador los descarga y verifica su SHA-256 la primera vez. La descarga no entra en lo medido.
- El módulo `bench` compila tres clases de prueba de `core` (el generador y la firma de prueba) para generar y firmar los comprobantes.

## Cómo repetir

```
bench/correr.sh            # corrida completa, unos 9 minutos
bench/correr.sh rapida     # corrida corta, solo para comprobar que funciona
```

Es equivalente a:

```
mvn -B -pl bench -am package
java -jar bench/target/benchmarks.jar -rf json -rff bench/target/resultados/jmh.json
```

Para una corrida corta: `java -jar bench/target/benchmarks.jar -wi 3 -i 5 -f 1`. Los resultados publicados están en `bench/resultados.json`; al repetir la medición hay que actualizar ese archivo, esta página y la fecha.
