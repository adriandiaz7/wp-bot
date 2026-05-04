package com.bot.wp.application;

import com.bot.wp.dto.telegram.TelegramUpdate;

public interface ChatUseCase {
    void process(TelegramUpdate update);
}