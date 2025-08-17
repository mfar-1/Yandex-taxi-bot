package org.example.yandextaxibot.service;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;

public interface KeyboardService {
    ReplyKeyboardMarkup getRequestContactKeyboard();
    InlineKeyboardMarkup getMainMenuKeyboard();
    InlineKeyboardMarkup getRideForKeyboard();
    InlineKeyboardMarkup getTaxiTypeKeyboard();
    InlineKeyboardMarkup getRatingKeyboard();
}