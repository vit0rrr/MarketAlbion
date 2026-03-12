package com.albion.market.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // O "**" significa que vai liberar TODAS as rotas (/mercado, /login, etc)
                .allowedOrigins("*") // O "*" libera qualquer site. (No futuro, você troca pelo domínio oficial do seu site)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Permite todos os tipos de ação
                .allowedHeaders("*");
    }
}