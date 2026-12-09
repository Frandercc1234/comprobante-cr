package io.github.frandercc1234.comprobantecr.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/** API REST stateless de validación: {@code POST /v1/validar}, {@code GET /v1/reglas}, {@code GET /v1/conjuntos}. */
@SpringBootApplication
@EnableConfigurationProperties(PropiedadesApi.class)
public class ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
