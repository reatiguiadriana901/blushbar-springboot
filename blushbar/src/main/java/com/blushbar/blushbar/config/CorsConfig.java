package com.blushbar.blushbar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String allowedOrigins) {

        CorsConfiguration configuration = new CorsConfiguration();

        // Qué páginas (frontends) pueden llamar a la API
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());

        // Qué encabezados puede mandar el frontend
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));

        // Qué métodos HTTP se permiten
        configuration.setAllowedMethods(List.of("GET", "POST"));

        // Qué encabezados de la respuesta puede leer el frontend
        configuration.setExposedHeaders(List.of("Location", "WWW-Authenticate"));

        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
