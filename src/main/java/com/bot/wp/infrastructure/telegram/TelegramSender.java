package com.bot.wp.infrastructure.telegram;

public interface TelegramSender {
    void send(String chatId, String text);
}