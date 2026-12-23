package com.mediaportal.cms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mediaPortalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Media Portal CMS API")
                        .version("1.0.0")
                        .description("REST API системы управления контентом для мультиформатного медиапортала "
                                + "(статьи, видео, подкасты и рейтинг популярного контента на Redis).")
                        .contact(new Contact()
                                .name("Media Portal CMS Team")));
    }
}