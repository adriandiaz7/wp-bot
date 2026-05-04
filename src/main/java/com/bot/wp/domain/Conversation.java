package com.bot.wp.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String chatId;

    @Column(columnDefinition = "TEXT")
    private String userMessage;

    @Column(columnDefinition = "TEXT")
    private String botResponse;

    private LocalDateTime createdAt;

    public Conversation() {}

    public Conversation(String chatId, String userMessage, String botResponse) {
        this.chatId = chatId;
        this.userMessage = userMessage;
        this.botResponse = botResponse;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getChatId() { return chatId; }
    public String getUserMessage() { return userMessage; }
    public String getBotResponse() { return botResponse; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}