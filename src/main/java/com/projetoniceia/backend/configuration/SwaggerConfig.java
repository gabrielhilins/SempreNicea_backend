package com.projetoniceia.backend.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Backend do Projeto Nicea")
                        .version("1.0.0")
                        .description("Esta APi foi construída para estruturar os serviços e regras de negócio do backend do Projeto Nicea.")
                        .contact(new Contact()
                            .name("Contruída por Gabriel Lins, Pedro Cezar, Mayara Nascimento, Jhones Bonifácio, Yuri Catunda, Arthur Vinícios e Carlos Eduardo.")
                            .url("https://sempre-nicea-front-neon.vercel.app/")
                            .email("semprenicea@gmail.com")));
    }
}