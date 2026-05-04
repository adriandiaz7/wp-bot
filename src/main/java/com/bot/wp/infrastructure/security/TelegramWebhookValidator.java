package com.bot.wp.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 🔐 VALIDACIÓN DE WEBHOOK DE TELEGRAM
 *
 * Verifica que el webhook sea legítimo y no una petición de un atacante.
 * Telegram puede ser configurado con un secreto en el webhook URL.
 */
@Component
public class TelegramWebhookValidator {

    @Value("${telegram.webhook.token:}")
    private String webhookToken;

    /**
     * Valida el token del webhook
     * @param providedToken Token enviado en la petición
     * @return true si es válido
     */
    public boolean isValid(String providedToken) {
        // Si no hay token configurado, acepta cualquier petición (solo para desarrollo)
        if (webhookToken == null || webhookToken.isEmpty()) {
            return true;
        }

        // En producción, comparar con el token configurado
        return webhookToken.equals(providedToken);
    }
}
