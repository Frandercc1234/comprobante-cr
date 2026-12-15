#!/usr/bin/env bash
# Corre los benchmarks de validación (paso 16) y deja los resultados en bench/target/resultados/.
# Uso (desde la raíz del repo, con Maven y JDK 21 en el PATH):
#   bench/correr.sh            # corrida completa (varios minutos)
#   bench/correr.sh rapida     # corrida corta, solo para comprobar que funciona
# Los XSD se descargan una vez a ~/.comprobante-cr/xsd/ en la primera corrida (necesita red esa vez).
set -euo pipefail
cd "$(dirname "$0")/.."

mvn -B -q -pl bench -am package -DskipTests
mkdir -p bench/target/resultados

JAR=bench/target/benchmarks.jar
if [ "${1:-}" = "rapida" ]; then
  java -jar "$JAR" -wi 2 -i 3 -f 1 -rf json -rff bench/target/resultados/jmh.json
else
  java -jar "$JAR" -rf json -rff bench/target/resultados/jmh.json
fi

echo "--- Primera validación en JVM nueva (5 corridas) ---"
for i in 1 2 3 4 5; do
  java -cp "$JAR" io.github.frandercc1234.comprobantecr.bench.PrimeraValidacion
done | tee bench/target/resultados/primera-validacion.txt
