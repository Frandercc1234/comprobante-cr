# ADR 0003: Límite de tamaño del XML en core

- Estado: aceptada
- Fecha: 2026-12-03
- Decidió: el autor (pedido explícito en la revisión del paso 3)

## Contexto

El blueprint (§7) dice que la API limita el cuerpo a 1 MB y que la librería no impone límite. Pero el DOM ocupa varias veces el tamaño del archivo, y un usuario de la librería o la CLI podría pasarle un archivo enorme y agotar la memoria.

## Decisión

`LectorSeguro` rechaza, antes de parsear, un XML de más de 10 MiB y devuelve un hallazgo `XML-TAMANO` (ERROR) que dice el tamaño recibido y el máximo. `Validador.conTamanoMaximo(bytes)` permite cambiar el tope.

## Consecuencias

- Un comprobante real pesa decenas de KB: el tope por defecto no afecta el uso normal.
- La API (paso 12) mantiene su propio límite de 1 MB y debe cortar la lectura del cuerpo antes de tener todos los bytes en memoria; este límite no sustituye ese control.
