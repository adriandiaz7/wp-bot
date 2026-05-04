package com.bot.wp.controller;

import com.bot.wp.application.ChatUseCase;
import com.bot.wp.dto.telegram.TelegramUpdate;
import com.bot.wp.infrastructure.security.TelegramWebhookValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * 🎯 CONTROLADOR REST - TELEGRAM WEBHOOK
 *
 * Recibe webhooks de Telegram cuando hay nuevos mensajes.
 * Telegram envía un POST a este endpoint cuando usuarios escriben al bot.
 *
 * Endpoint: POST http://tudominio.com/telegram
 * Payload: JSON con estructura de TelegramUpdate
 */
@RestController
@RequestMapping("/telegram")
public class TelegramController {

    private static final Logger logger = LoggerFactory.getLogger(TelegramController.class);

    private final ChatUseCase chatUseCase;
    private final TelegramWebhookValidator webhookValidator;

    /**
     * Constructor con inyección de dependencias
     * @param chatUseCase: Caso de uso para procesar mensajes
     * @param webhookValidator: Validador de seguridad del webhook
     */
    public TelegramController(ChatUseCase chatUseCase, TelegramWebhookValidator webhookValidator) {
        this.chatUseCase = chatUseCase;
        this.webhookValidator = webhookValidator;
    }

    /**
     * 📥 Recibe mensaje de Telegram
     *
     * @param update: Objeto deserializado de Telegram con estructura:
     *                {
     *                  "message": {
     *                    "text": "Hola bot",
     *                    "chat": {
     *                      "id": 123456789
     *                    }
     *                  }
     *                }
     *
     * @param token: Token de seguridad (opcional, en query param)
     * @return Ok() si se procesó correctamente
     */
    @PostMapping
    public ResponseEntity<Void> receive(
            @RequestBody TelegramUpdate update,
            @RequestParam(required = false) String token) {

        logger.info("📩 Webhook recibido de Telegram");

        try {
            // Validar el token del webhook (seguridad)
            if (!webhookValidator.isValid(token)) {
                logger.warn("⚠️ Intento de acceso sin autorización al webhook");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // Validar que el mensaje tenga contenido
            if (update == null || update.message() == null || update.message().text() == null) {
                logger.warn("⚠️ Mensaje vacío recibido");
                return ResponseEntity.ok().build();
            }

            logger.info("✅ Mensaje válido recibido: {}", update.message().text().substring(0, Math.min(50, update.message().text().length())));

            // Procesar el mensaje (la lógica real está en ChatUseCaseImpl)
            chatUseCase.process(update);

            logger.info("✅ Mensaje procesado exitosamente");
            return ResponseEntity.ok().build();

        } catch (Exception ex) {
            logger.error("❌ Error procesando webhook de Telegram: {}", ex.getMessage(), ex);
            // Retornamos OK igual para que Telegram no reintente
            return ResponseEntity.ok().build();
        }
    }
}