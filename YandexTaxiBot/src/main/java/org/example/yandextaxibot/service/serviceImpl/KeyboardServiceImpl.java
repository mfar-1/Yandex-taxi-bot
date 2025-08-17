package org.example.yandextaxibot.service.serviceImpl;

import org.example.yandextaxibot.service.KeyboardService;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import java.util.List;

@Service
public class KeyboardServiceImpl implements KeyboardService {

    @Override
    public ReplyKeyboardMarkup getRequestContactKeyboard() {
        KeyboardButton button = KeyboardButton.builder().text("📱 Raqamni yuborish").requestContact(true).build();
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(new KeyboardRow(List.of(button))))
                .resizeKeyboard(true)
                .oneTimeKeyboard(true)
                .build();
    }

    @Override
    public InlineKeyboardMarkup getMainMenuKeyboard() {
        InlineKeyboardButton yandexBtn = InlineKeyboardButton.builder().text("🚕 Yandex Taxi chaqirish").callbackData("order_yandex").build();
        InlineKeyboardButton taxiManBtn = InlineKeyboardButton.builder().text("👨‍✈️ Taxi man (tez kunda)").callbackData("taxi_man").build();
        return new InlineKeyboardMarkup(List.of(List.of(yandexBtn), List.of(taxiManBtn)));
    }

    @Override
    public InlineKeyboardMarkup getRideForKeyboard() {
        InlineKeyboardButton myselfBtn = InlineKeyboardButton.builder().text("✅ Men boraman").callbackData("myself").build();
        InlineKeyboardButton someoneElseBtn = InlineKeyboardButton.builder().text("👤 Boshqa odam uchun").callbackData("someone_else").build();
        return new InlineKeyboardMarkup(List.of(List.of(myselfBtn, someoneElseBtn)));
    }

    @Override
    public InlineKeyboardMarkup getTaxiTypeKeyboard() {
        InlineKeyboardButton standartBtn = InlineKeyboardButton.builder().text("🚙 Standart").callbackData("standart").build();
        InlineKeyboardButton comfortBtn = InlineKeyboardButton.builder().text("💎 Comfort").callbackData("comfort").build();
        return new InlineKeyboardMarkup(List.of(List.of(standartBtn, comfortBtn)));
    }

    @Override
    public InlineKeyboardMarkup getRatingKeyboard() {
        InlineKeyboardButton r1 = InlineKeyboardButton.builder().text("⭐").callbackData("rate_1").build();
        InlineKeyboardButton r2 = InlineKeyboardButton.builder().text("⭐⭐").callbackData("rate_2").build();
        InlineKeyboardButton r3 = InlineKeyboardButton.builder().text("⭐⭐⭐").callbackData("rate_3").build();
        InlineKeyboardButton r4 = InlineKeyboardButton.builder().text("⭐⭐⭐⭐").callbackData("rate_4").build();
        InlineKeyboardButton r5 = InlineKeyboardButton.builder().text("⭐⭐⭐⭐⭐").callbackData("rate_5").build();
        return new InlineKeyboardMarkup(List.of(List.of(r1, r2, r3, r4, r5)));
    }
}