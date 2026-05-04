package com.bot.wp.application;

import com.bot.wp.domain.service.AIService;
import com.bot.wp.dto.telegram.TelegramUpdate;
import com.bot.wp.infrastructure.telegram.TelegramSender;
import com.bot.wp.infrastructure.repository.ConversationRepository;
import com.bot.wp.domain.Conversation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 🎯 CASO DE USO - PROCESAR CHAT
 *
 * Orquesta la lógica de negocio del bot:
 * 1. Recibe mensaje de usuario
 * 2. Si es sobre "precio": respuesta predefinida
 * 3. Si no: consulta IA (Groq)
 * 4. Envía respuesta por Telegram
 * 5. Guarda conversación en base de datos
 *
 * Este es el corazón del bot - aquí va la lógica de negocio.
 */
@Service
public class ChatUseCaseImpl implements ChatUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ChatUseCaseImpl.class);

    private final AIService aiService;
    private final TelegramSender sender;
    private final ConversationRepository repository;

    /**
     * Constructor con inyección de dependencias
     * @param aiService: Para consultar IA (Groq)
     * @param sender: Para enviar mensajes por Telegram
     * @param repository: Para guardar en BD
     */
    public ChatUseCaseImpl(AIService aiService, TelegramSender sender, ConversationRepository repository) {
        this.aiService = aiService;
        this.sender = sender;
        this.repository = repository;
    }

    /**
     * 🎯 Procesa un mensaje de Telegram
     *
     * Flujo:
     * 1. Extrae texto y chatId del mensaje
     * 2. Decide: respuesta fija o consultar IA
     * 3. Envía respuesta
     * 4. Guarda en BD para auditoría
     *
     * @param update: Mensaje de Telegram con estructura deserializada
     */
    @Override
    public void process(TelegramUpdate update) {
        try {
            String text = update.message().text();
            String chatId = update.message().chat().id().toString();

            logger.info("🔄 Procesando mensaje del usuario. ChatId: {}, Texto: {}", chatId, text);

            String response;

            // Lógica de negocio: detectar palabras clave
            if (text.toLowerCase().contains("precio") || text.toLowerCase().contains("costo")) {
                logger.info("💰 Pregunta sobre precio detectada");
                response = "💰 Nuestros precios empiezan desde $20.000 COP.\n\n" +
                          "Para más información, visita nuestro sitio web o escribe '¿qué servicios ofrecen?'";
            } else if (text.toLowerCase().contains("hola") || text.toLowerCase().contains("hi")) {
                logger.info("👋 Saludo detectado");
                response = "👋 ¡Hola! Soy tu asistente de negocio. Puedo ayudarte con información sobre nuestros servicios, precios y más.\n\n" +
                          "Escribe alguna pregunta o pregunta por '¿qué servicios ofrecen?'";
            } else {
                // Para cualquier otra pregunta: consultar IA
                logger.info("🤖 Consultando IA Groq para respuesta personalizada");
                response = aiService.getResponse(text);
            }

            logger.info("📤 Enviando respuesta: {}", response.substring(0, Math.min(50, response.length())) + "...");

            // Enviar respuesta por Telegram
            sender.send(chatId, response);

            // Guardar en BD para auditoría
            Conversation conversation = new Conversation(chatId, text, response);
            repository.save(conversation);
            logger.info("💾 Conversación guardada en BD");

        } catch (Exception ex) {
            logger.error("❌ Error procesando mensaje: {}", ex.getMessage(), ex);
            // No re-lanzar excepción para que no falle el webhook
        }
    }
}