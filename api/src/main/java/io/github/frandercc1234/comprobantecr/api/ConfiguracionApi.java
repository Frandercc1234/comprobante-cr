package io.github.frandercc1234.comprobantecr.api;

import io.github.frandercc1234.comprobantecr.Validador;
import io.github.frandercc1234.comprobantecr.reglas.CatalogoReglas;
import io.github.frandercc1234.comprobantecr.reglas.ConjuntoReglas;
import io.github.frandercc1234.comprobantecr.resultado.TipoComprobante;
import io.github.frandercc1234.comprobantecr.xsd.CargadorEsquemas;
import io.github.frandercc1234.comprobantecr.xsd.EsquemaNoDisponibleException;
import jakarta.servlet.MultipartConfigElement;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.catalina.Context;
import org.apache.catalina.Valve;
import org.apache.catalina.core.StandardHost;
import org.apache.catalina.valves.ErrorReportValve;
import org.apache.coyote.http11.AbstractHttp11Protocol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.DefaultCorsProcessor;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * Piezas de la API. Los filtros propios se registran con la máxima prioridad, antes que los de Spring (que además no
 * leen cuerpos: {@code FormContentFilter} y {@code HiddenHttpMethodFilter} están apagados). Orden:
 * <ol>
 *   <li>{@link FiltroRespuesta}: cabeceras de seguridad y registro de acceso;</li>
 *   <li>CORS: responde los preflight y rechaza orígenes no permitidos;</li>
 *   <li>{@link FiltroLimiteUso}: 429 sin leer el cuerpo;</li>
 *   <li>{@link FiltroEntrada}: 413 por {@code Content-Length} y 415 por tipo de contenido.</li>
 * </ol>
 */
@Configuration(proxyBeanMethods = false)
class ConfiguracionApi {

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracionApi.class);

    /** Partes de un formulario multipart: el campo archivo y algún campo de más; el resto es abuso. */
    private static final int MAX_PARTES = 5;

    @Bean
    CargadorEsquemas cargadorEsquemas(PropiedadesApi propiedades) {
        return propiedades.xsdDir().isEmpty()
                ? CargadorEsquemas.porDefecto()
                : new CargadorEsquemas(Path.of(propiedades.xsdDir()));
    }

    /** Un {@link Validador} por conjunto de reglas, con el tamaño máximo de la API también en core. */
    @Bean
    MotorValidacion motorValidacion(CargadorEsquemas cargador, PropiedadesApi propiedades) {
        Map<String, Validador> validadores = CatalogoReglas.conjuntos().stream().collect(Collectors.toUnmodifiableMap(
                ConjuntoReglas::id,
                c -> Validador.conConjunto(c.id(), cargador).conTamanoMaximo(propiedades.tamanoMaximoBytes())));
        return (conjunto, xml) -> validadores.get(conjunto).validar(xml);
    }

    @Bean(destroyMethod = "close")
    ServicioValidacion servicioValidacion(MotorValidacion motor, PropiedadesApi propiedades) {
        return new ServicioValidacion(motor, propiedades.tiempoMaximo(), propiedades.hilosValidacion(),
                propiedades.colaValidacion());
    }

    /**
     * Compila los esquemas al arrancar para que la primera validación no pague ese costo. Si no están, la API
     * arranca igual (health responde) y {@code /v1/validar} contesta 503 hasta que estén.
     */
    @Bean
    ApplicationRunner precargarEsquemas(CargadorEsquemas cargador) {
        return argumentos -> {
            try {
                for (TipoComprobante tipo : TipoComprobante.values()) {
                    cargador.esquema(tipo);
                }
                LOG.info("Esquemas XSD del conjunto {} listos", cargador.conjunto());
            } catch (EsquemaNoDisponibleException e) {
                LOG.warn("Esquema XSD oficial no disponible al arrancar: {}. /v1/validar responderá 503.", e.archivo());
            }
        };
    }

    @Bean
    FilterRegistrationBean<FiltroRespuesta> filtroRespuesta() {
        return registro(new FiltroRespuesta(), 1);
    }

    @Bean
    FilterRegistrationBean<CorsFilter> filtroCors(PropiedadesApi propiedades) {
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        List<String> origenes = propiedades.origenesCors();
        if (!origenes.isEmpty()) {
            CorsConfiguration cors = new CorsConfiguration();
            cors.setAllowedOrigins(origenes);
            cors.setAllowedMethods(List.of("GET", "POST"));
            cors.setAllowedHeaders(List.of(HttpHeaders.CONTENT_TYPE));
            cors.setExposedHeaders(List.of(HttpHeaders.RETRY_AFTER));
            cors.setAllowCredentials(false);
            cors.setMaxAge(600L);
            fuente.registerCorsConfiguration("/v1/**", cors);
        }
        CorsFilter filtro = new CorsFilter(fuente);
        filtro.setCorsProcessor(new ProcesadorCors());
        return registro(filtro, 2);
    }

    @Bean
    FilterRegistrationBean<FiltroLimiteUso> filtroLimiteUso(PropiedadesApi propiedades) {
        LimitadorPorIp limitador = new LimitadorPorIp(propiedades.limitePorMinuto(), propiedades.ventanaLimite(),
                propiedades.maxClientesLimite());
        return registro(new FiltroLimiteUso(limitador, new EnCursoPorCliente(propiedades.maxEnCursoPorCliente()),
                new ResolutorIp(propiedades.proxiesConfiables()), propiedades.limitePorMinuto(),
                propiedades.tamanoMaximoBytes()), 3);
    }

    @Bean
    FilterRegistrationBean<FiltroEntrada> filtroEntrada(PropiedadesApi propiedades) {
        return registro(new FiltroEntrada(propiedades.tamanoMaximoBytes(), propiedades.tamanoMaximoMultipart()), 4);
    }

    /**
     * Multipart: el archivo hasta el máximo, el formulario completo con un margen para cabeceras, y todo en memoria
     * (el umbral para pasar a disco es mayor que el formulario completo: el XML nunca toca el disco).
     */
    @Bean
    MultipartConfigElement multipartConfigElement(PropiedadesApi propiedades) {
        long formulario = propiedades.tamanoMaximoMultipart();
        return new MultipartConfigElement("", propiedades.tamanoMaximoBytes(), formulario, (int) formulario + 1);
    }

    /** Límites del conector que dependen del tamaño máximo; los tiempos de espera están en application.yml. */
    @Bean
    WebServerFactoryCustomizer<TomcatServletWebServerFactory> limitesTomcat(PropiedadesApi propiedades) {
        int formulario = (int) propiedades.tamanoMaximoMultipart();
        return fabrica -> {
            fabrica.addContextCustomizers(ConfiguracionApi::instalarValvulaErrores);
            fabrica.addContextCustomizers(contexto -> contexto.getPipeline().addValve(new ValvulaSinDrenaje()));
            fabrica.addConnectorCustomizers(conector -> {
            conector.setMaxPostSize(formulario);
            conector.setMaxPartCount(MAX_PARTES);
            conector.setMaxPartHeaderSize(1024);
            conector.setXpoweredBy(false);
            if (conector.getProtocolHandler() instanceof AbstractHttp11Protocol<?> http) {
                // Tras un 413 Tomcat descarta hasta este tamaño antes de cerrar la conexión.
                http.setMaxSwallowSize(formulario);
                // "100 Continue" solo cuando la aplicación lee el cuerpo: un 413, 415 o 429 sale sin que el
                // cliente llegue a mandarlo (por defecto Tomcat lo invita a enviar antes de decidir).
                http.setContinueResponseTiming("onRead");
                http.setMaxTrailerSize(1024);
                http.setServer(null);
            }
            });
        };
    }

    /**
     * Cambia la válvula de errores del host (la de Tomcat, o la que pone Spring Boot) por {@link ValvulaErrores}. Este
     * personalizador corre después del de Spring Boot, así que retira la que ese haya agregado.
     */
    private static void instalarValvulaErrores(Context contexto) {
        if (contexto.getParent() instanceof StandardHost host) {
            host.setErrorReportValveClass(ValvulaErrores.class.getName());
            for (Valve valvula : host.getPipeline().getValves()) {
                if (valvula instanceof ErrorReportValve && !(valvula instanceof ValvulaErrores)) {
                    host.getPipeline().removeValve(valvula);
                }
            }
            host.getPipeline().addValve(new ValvulaErrores());
        }
    }

    private static <F extends jakarta.servlet.Filter> FilterRegistrationBean<F> registro(F filtro, int orden) {
        FilterRegistrationBean<F> registro = new FilterRegistrationBean<>(filtro);
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE + orden);
        registro.addUrlPatterns("/*");
        return registro;
    }

    /** Un origen no permitido recibe 403 en {@code problem+json} en vez del texto plano por defecto de Spring. */
    static final class ProcesadorCors extends DefaultCorsProcessor {
        @Override
        protected void rejectRequest(ServerHttpResponse respuesta) throws IOException {
            if (respuesta instanceof ServletServerHttpResponse servlet) {
                Problemas.escribir(servlet.getServletResponse(), 403, Problemas.titulo(403),
                        "El origen de la solicitud no está permitido.", Map.of());
            } else {
                super.rejectRequest(respuesta);
            }
        }
    }
}
