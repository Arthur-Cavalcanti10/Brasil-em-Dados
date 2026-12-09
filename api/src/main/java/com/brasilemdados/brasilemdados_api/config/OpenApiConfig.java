package com.brasilemdados.brasilemdados_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI brasilEmDadosOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Brasil em Dados - API")
                .version("0.1.0")
                .description("Indicadores publicos do IBGE por estado e municipio: ranking, mapa, perfil e comparador."));
    }
}
