package com.bot.wp.infrastructure.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 📤 SERVICIO DE ENVÍO DE MENSAJES - TELEGRAM
 *
 * Envía mensajes de respuesta a través de Telegram Bot API.
 *
 * Flujo:
 * 1. Recibe chatId (identificador de usuario) y texto
 * 2. Construye URL con el token del bot
 * 3. Crea payload JSON
 * 4. Envía POST a Telegram
 * 5. Si falla, registra error
 */
@Service
public class TelegramSenderImpl implements TelegramSender {

    private static final Logger logger = LoggerFactory.getLogger(TelegramSenderImpl.class);
    private static final String TELEGRAM_API_BASE_URL = "https://api.telegram.org/bot";
    private static final String SEND_MESSAGE_ENDPOINT = "/sendMessage";

    @Value("${telegram.token}")
    private String token;

    private final RestTemplate restTemplate;

    /**
     * Constructor con inyección de RestTemplate
     */
    public TelegramSenderImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void send(String chatId, String text) {
        try {
            logger.info("📤 Enviando mensaje a Telegram. ChatId: {}, Texto: {}", chatId, text.substring(0, Math.min(50, text.length())) + "...");

            // Validar inputs
            if (chatId == null || chatId.isEmpty()) {
                throw new IllegalArgumentException("❌ chatId no puede estar vacío");
            }
            if (text == null || text.isEmpty()) {
                throw new IllegalArgumentException("❌ El mensaje no puede estar vacío");
            }
            if (token == null || token.isEmpty()) {
                throw new IllegalArgumentException("❌ TELEGRAM_TOKEN no configurado");
            }

            // Construir URL con token
            String url = TELEGRAM_API_BASE_URL + token + SEND_MESSAGE_ENDPOINT;

            // Construir payload
            Map<String, String> body = new HashMap<>();
            body.put("chat_id", chatId);
            body.put("text", text);

            // Enviar
            logger.debug("🔗 Conectando a Telegram API...");
            restTemplate.postForObject(url, body, String.class);

            logger.info("✅ Mensaje enviado a Telegram exitosamente");

        } catch (RestClientException ex) {
            logger.error("❌ Error conectando a Telegram API: {}", ex.getMessage(), ex);
            throw ex;
        } catch (Exception ex) {
            logger.error("❌ Error enviando mensaje a Telegram: {}", ex.getMessage(), ex);
            throw ex;
        }
    }
}