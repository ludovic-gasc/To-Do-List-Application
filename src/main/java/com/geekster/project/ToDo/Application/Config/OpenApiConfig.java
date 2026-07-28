package com.geekster.project.ToDo.Application.Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI todoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("To-Do List API")
                        .description("REST API for managing to-do items — create, read, update status, and delete todos.")
                        .version("0.0.1-SNAPSHOT")
                        .contact(new Contact()
                                .name("Ludovic Gasc")
                                .url("https://github.com/LudovicGasc/To-Do-List-Application"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
