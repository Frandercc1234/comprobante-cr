# API de comprobante-cr. Contexto: la raíz del repositorio.
#   docker build -t comprobante-cr-api -f api/Dockerfile .
#
# Etapa 1 compila con el JDK; etapa 2 descarga y verifica los XSD oficiales (ADR 0001: no se redistribuyen en el
# repositorio, se descargan al construir la imagen); etapa 3 solo tiene el JRE, el jar y los XSD, y corre sin
# privilegios. La imagen no lleva secretos ni se publica en ningún registro: Render la construye desde el repo.

# Imágenes base fijadas por digest (índice multiplataforma): el build no cambia si alguien mueve la etiqueta.
# Para actualizarlas: docker buildx imagetools inspect <imagen:etiqueta>.
FROM maven:3.9.11-eclipse-temurin-21@sha256:6fdc855a6ed81d288ca7ca37ac6ff5e9308b612485c0801d70b25a858c83d237 AS construccion
WORKDIR /src
# Solo lo que necesita el build de api (.dockerignore deja fuera el resto). Los POM de cli y bench hacen falta
# porque el POM padre los lista como módulos.
COPY pom.xml ./
COPY core/pom.xml core/
COPY cli/pom.xml cli/
COPY bench/pom.xml bench/
COPY api/pom.xml api/
COPY core/src/main core/src/main
COPY api/src/main api/src/main
# Las pruebas corren en la CI (mvn verify); aquí solo se empaqueta.
RUN mvn -B -ntp -pl api -am -Dmaven.test.skip=true package

# Descarga los XSD con core (URL de docs/fuentes.md, User-Agent del proyecto, SHA-256 verificado) y los vuelve a
# verificar desde /xsd. Si Hacienda no responde o un hash no coincide, el build falla aquí. La caché de core crea
# los archivos con permiso 600 (solo root): se dejan en solo lectura para todos, porque la API no corre como root.
RUN java -Duser.home=/tmp/preparar \
        -Dloader.main=io.github.frandercc1234.comprobantecr.api.PrepararEsquemas \
        -cp api/target/comprobante-cr-api.jar org.springframework.boot.loader.launch.PropertiesLauncher /xsd \
    && rm -rf /tmp/preparar \
    && chmod 0755 /xsd && chmod 0444 /xsd/*

FROM eclipse-temurin:21-jre-alpine@sha256:5d7689f47d670aca766b9503a70bccc2d73b4eb9221ae8f714ae958313c4ce70
RUN addgroup -S -g 10001 app && adduser -S -D -H -u 10001 -G app -s /sbin/nologin app
WORKDIR /app
# Archivos de root y solo lectura para el usuario de la aplicación.
COPY --from=construccion /src/api/target/comprobante-cr-api.jar /app/app.jar
COPY --from=construccion /xsd /app/xsd
# Memoria: el heap es un porcentaje del límite del contenedor (MaxRAMPercentage), no un -Xmx fijo. Con los 512 MB de
# Render free da unos 317 MB de heap; con los 300 MB de la CI, unos 186 MB. SerialGC: un solo hilo de GC y menos
# memoria nativa. gc+init deja en el log de arranque el heap máximo
# calculado ("Heap Max Capacity"), sin datos de usuarios. Esta es la configuración real: la CI prueba la imagen tal cual, sin pasarle opciones de JVM.
ENV PORT=8080 \
    XSD_DIR=/app/xsd \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=62 -XX:+UseSerialGC -Xlog:gc+init"
USER 10001:10001
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -q -O /dev/null "http://127.0.0.1:${PORT}/actuator/health" || exit 1
# ExitOnOutOfMemoryError va aquí y no en JAVA_TOOL_OPTIONS, que Render puede reemplazar: sin memoria, el proceso
# termina y Render lo reinicia en vez de seguir en un estado inconsistente.
ENTRYPOINT ["java", "-XX:+ExitOnOutOfMemoryError", "-jar", "/app/app.jar"]
