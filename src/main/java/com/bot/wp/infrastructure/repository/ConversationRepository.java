package com.bot.wp.infrastructure.repository;

import com.bot.wp.domain.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {}