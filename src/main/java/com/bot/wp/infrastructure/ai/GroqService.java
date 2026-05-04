package com.bot.wp.infrastructure.ai;

import com.bot.wp.domain.service.AIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 🤖 SERVICIO DE INTELIGENCIA ARTIFICIAL - GROQ
 *
 * Llama a la API de Groq para obtener respuestas inteligentes
 * usando el modelo Llama 3.3 70B.
 *
 * Flujo:
 * 1. Recibe un mensaje del usuario
 * 2. Construye petición HTTP con headers y body
 * 3. Envía a API de Groq
 * 4. Parsea respuesta y extrae el contenido
 * 5. Retorna la respuesta de IA
 */
@Service
public class GroqService implements AIService {

    private static final Logger logger = LoggerFactory.getLogger(GroqService.class);
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Value("${groq.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    /**
     * Constructor con inyección de RestTemplate
     * (en lugar de crear nueva instancia en cada llamada)
     */
    public GroqService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String getResponse(String userMessage) {
        logger.info("📤 Enviando mensaje a Groq: {}", userMessage);

        try {
            // Validar API key
            if (apiKey == null || apiKey.isEmpty()) {
                throw new IllegalArgumentException("❌ GROQ_API_KEY no configurada");
            }

            // Construir headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Construir body de la petición
            Map<String, Object> body = new HashMap<>();
            body.put("model", "llama-3.3-70b-versatile");
            body.put("messages", List.of(
                Map.of("role", "system", "content", "Eres asistente de negocio amable y conciso. Responde en máximo 2 párrafos."),
                Map.of("role", "user", "content", userMessage)
            ));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            // Hacer la petición
            logger.debug("🔗 Conectando a Groq API...");
            Map response = restTemplate.postForObject(GROQ_API_URL, request, Map.class);

            if (response == null) {
                throw new RuntimeException("Respuesta vacía de Groq");
            }

            // Parsear respuesta
            List<Map> choices = (List<Map>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("No hay respuestas en la API de Groq");
            }

            Map message = (Map) choices.get(0).get("message");
            String content = message.get("content").toString();

            logger.info("✅ Respuesta recibida de Groq");
            return content;

        } catch (RestClientException ex) {
            logger.error("❌ Error conectando a Groq API: {}", ex.getMessage(), ex);
            throw ex;
        } catch (Exception ex) {
            logger.error("❌ Error procesando respuesta de Groq: {}", ex.getMessage(), ex);
            throw ex;
        }
    }
}