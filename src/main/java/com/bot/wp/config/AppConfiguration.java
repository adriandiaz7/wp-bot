package com.bot.wp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 🔧 CONFIGURACIÓN GLOBAL DE LA APLICACIÓN
 *
 * Esta clase define beans reutilizables en toda la app para:
 * - RestTemplate: HTTP client reutilizable (en lugar de crear instancia en cada uso)
 * - Configuraciones centralizadas
 */
@Configuration
public class AppConfiguration {

    /**
     * 📡 Bean RestTemplate Reutilizable
     *
     * En lugar de hacer:
     *   RestTemplate rest = new RestTemplate();  ❌ En cada método
     *
     * Ahora inyectamos:
     *   @Autowired RestTemplate restTemplate;   ✅ Una única instancia compartida
     *
     * Ventajas:
     * - Una única instancia para toda la app
     * - Connection pooling
     * - Interceptores globales
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
