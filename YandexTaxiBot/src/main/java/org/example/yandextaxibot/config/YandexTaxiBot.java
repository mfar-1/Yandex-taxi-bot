package org.example.yandextaxibot.config;

import lombok.extern.slf4j.Slf4j;
import org.example.yandextaxibot.dto.OrderDto;
import org.example.yandextaxibot.entity.Driver;
import org.example.yandextaxibot.entity.User;
import org.example.yandextaxibot.enums.BotState;
import org.example.yandextaxibot.mapper.UserMapper;
import org.example.yandextaxibot.service.DriverService;
import org.example.yandextaxibot.service.KeyboardService;
import org.example.yandextaxibot.service.OrderCache;
import org.example.yandextaxibot.service.UserService;
import org.gavaghan.geodesy.Ellipsoid;
import org.gavaghan.geodesy.GeodeticCalculator;
import org.gavaghan.geodesy.GlobalCoordinates;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Contact;
import org.telegram.telegrambots.meta.api.objects.Location;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class YandexTaxiBot extends TelegramLongPollingBot {

    private final String botUsername;
    private final UserService userService;
    private final KeyboardService keyboardService;
    private final DriverService driverService;
    private final OrderCache orderCache;
    private final UserMapper userMapper;

    public YandexTaxiBot(@Value("${telegram.bot.token}") String botToken,
                         @Value("${telegram.bot.username}") String botUsername,
                         UserService userService,
                         KeyboardService keyboardService,
                         DriverService driverService,
                         OrderCache orderCache,
                         UserMapper userMapper) {
        super(botToken);
        this.botUsername = botUsername;
        this.userService = userService;
        this.keyboardService = keyboardService;
        this.driverService = driverService;
        this.orderCache = orderCache;
        this.userMapper = userMapper;
    }

    @Override
    public void onUpdateReceived(Update update) {
        long chatId;
        if (update.hasMessage()) {
            chatId = update.getMessage().getChatId();
        } else if (update.hasCallbackQuery()) {
            chatId = update.getCallbackQuery().getFrom().getId();
        } else {
            return;
        }

        User user = userService.findOrCreateUser(chatId);
        BotState currentState = user.getState();

        if (update.hasMessage() && update.getMessage().hasText() && update.getMessage().getText().equals("/start")) {
            handleStart(user);
            return;
        }

        if (update.hasCallbackQuery()) {
            handleCallback(user, update);
            return;
        }

        if (update.hasMessage()) {
            handleMessage(user, update, currentState);
        }
    }

    private void handleMessage(User user, Update update, BotState currentState) {
        switch (currentState) {
            case AWAITING_PHONE:
                if (update.getMessage().hasContact()) handleContact(user, update.getMessage().getContact());
                else sendMessage(user.getChatId(), "Iltimos, pastdagi tugma orqali raqamingizni yuboring.");
                break;
            case AWAITING_FULL_NAME:
                if (update.getMessage().hasText()) handleFullName(user, update.getMessage().getText());
                else sendMessage(user.getChatId(), "Iltimos, ism va familiyangizni matn ko'rinishida kiriting.");
                break;
            case AWAITING_START_LOCATION:
                if (update.getMessage().hasLocation()) handleStartLocation(user, update.getMessage().getLocation());
                else sendMessage(user.getChatId(), "Iltimos, turgan joyingizni LOKATSIYA ko'rinishida yuboring.");
                break;
            case AWAITING_DESTINATION:
                if (update.getMessage().hasLocation()) handleDestination(user, update.getMessage().getLocation());
                else sendMessage(user.getChatId(), "Iltimos, boradigan manzilingizni LOKATSIYA ko'rinishida yuboring.");
                break;
            case AWAITING_PASSENGER_NAME:
                if (update.getMessage().hasText()) handlePassengerName(user, update.getMessage().getText());
                else sendMessage(user.getChatId(), "Iltimos, yo'lovchining ismini matn ko'rinishida kiriting.");
                break;
            case AWAITING_PASSENGER_PHONE:
                if (update.getMessage().hasText()) handlePassengerPhone(user, update.getMessage().getText());
                else sendMessage(user.getChatId(), "Iltimos, yo'lovchining telefon raqamini matn ko'rinishida kiriting.");
                break;
        }
    }

    private void handleCallback(User user, Update update) {
        String data = update.getCallbackQuery().getData();
        long messageId = update.getCallbackQuery().getMessage().getMessageId();

        switch (user.getState()) {
            case MAIN_MENU:
                handleMainMenuCallback(user, data, messageId);
                break;
            case AWAITING_RIDE_FOR:
                handleRideForCallback(user, data, messageId);
                break;
            case AWAITING_TAXI_TYPE:
                handleTaxiTypeCallback(user, data, messageId);
                break;
            case AWAITING_RATING:
                handleRatingCallback(user, data, messageId);
                break;
        }
    }

    private void handleStart(User user) {
        orderCache.removeOrder(user.getChatId());
        user.setState(BotState.AWAITING_PHONE);
        userService.saveUser(user);

        SendMessage message = new SendMessage(String.valueOf(user.getChatId()),
                "Assalomu alaykum! Botga xush kelibsiz." +
                "\nIltimos, telefon raqamingizni yuboring.");
        message.setReplyMarkup(keyboardService.getRequestContactKeyboard());
        sendMessage(message);
    }

    private void handleContact(User user, Contact contact) {
        user.setPhoneNumber(contact.getPhoneNumber());
        user.setState(BotState.AWAITING_FULL_NAME);
        userService.saveUser(user);

        SendMessage message = new SendMessage(String.valueOf(user.getChatId()),
                "Rahmat! Endi ism va familiyangizni kiriting.");
        message.setReplyMarkup(new ReplyKeyboardRemove(true));
        sendMessage(message);
    }

    private void handleFullName(User user, String fullName) {
        user.setFullName(fullName);
        user.setState(BotState.MAIN_MENU);
        userService.saveUser(user);

        SendMessage message = new SendMessage(String.valueOf(user.getChatId()),
                "Xush kelibsiz, " + fullName + "!" +
                "\nQuyidagi xizmatlardan birini tanlang:");
        message.setReplyMarkup(keyboardService.getMainMenuKeyboard());
        sendMessage(message);
    }

    private void handleMainMenuCallback(User user, String data, long messageId) {
        if ("order_yandex".equals(data)) {
            user.setState(BotState.AWAITING_START_LOCATION);
            userService.saveUser(user);
            editMessage(user.getChatId(), messageId, "Siz turgan joyni (lokatsiya) yuboring.");
        } else {
            editMessage(user.getChatId(), messageId, "Bu bo'lim hozircha ishlab chiqilmoqda.");
        }
    }

    private void handleStartLocation(User user, Location location) {
        OrderDto order = orderCache.getOrCreateOrder(user.getChatId());
        order.setStartLocation(location);

        user.setState(BotState.AWAITING_DESTINATION);
        userService.saveUser(user);
        sendMessage(user.getChatId(), "Rahmat! Endi qayerga bormoqchiligingizni (lokatsiya) yuboring.");
    }

    private void handleDestination(User user, Location location) {
        OrderDto order = orderCache.getOrCreateOrder(user.getChatId());
        order.setDestination(location);

        user.setState(BotState.AWAITING_RIDE_FOR);
        userService.saveUser(user);

        SendMessage message = new SendMessage(String.valueOf(user.getChatId()), "Bu taksi kim uchun?");
        message.setReplyMarkup(keyboardService.getRideForKeyboard());
        sendMessage(message);
    }

    private void handleRideForCallback(User user, String data, long messageId) {
        OrderDto order = orderCache.getOrCreateOrder(user.getChatId());
        order.setRideFor(data);

        user.setState(BotState.AWAITING_TAXI_TYPE);
        userService.saveUser(user);

        EditMessageText message = new EditMessageText();
        message.setChatId(user.getChatId());
        message.setMessageId((int) messageId);
        message.setText("Taksi turini tanlang:");
        message.setReplyMarkup(keyboardService.getTaxiTypeKeyboard());
        editMessage(message);
    }

    private void handleTaxiTypeCallback(User user, String data, long messageId) {
        OrderDto order = orderCache.getOrCreateOrder(user.getChatId());
        order.setTaxiType(data);

        if ("someone_else".equals(order.getRideFor())) {
            user.setState(BotState.AWAITING_PASSENGER_NAME);
            userService.saveUser(user);
            editMessage(user.getChatId(), messageId, "Yo'lovchining to'liq ism-familiyasini kiriting:");
        } else {
            processOrder(user, order, messageId);
        }
    }

    private void handlePassengerName(User user, String name) {
        OrderDto order = orderCache.getOrCreateOrder(user.getChatId());
        order.setPassengerName(name);

        user.setState(BotState.AWAITING_PASSENGER_PHONE);
        userService.saveUser(user);
        sendMessage(user.getChatId(), "Yo'lovchining telefon raqamini kiriting (masalan: +998901234567):");
    }

    private void handlePassengerPhone(User user, String phone) {
        if (isValidPhoneNumber(phone)) {
            OrderDto order = orderCache.getOrCreateOrder(user.getChatId());
            order.setPassengerPhone(phone);
            processOrder(user, order, null);
        } else {
            sendMessage(user.getChatId(), "❌ Noto'g'ri format.\nIltimos, telefon raqamni to'liq va to'g'ri kiriting (masalan: +998901234567).");
        }
    }

    private void processOrder(User user, OrderDto order, Long messageId) {
        userMapper.updateEntityFromDto(order, user);
        userService.saveUser(user);

        GlobalCoordinates start = new GlobalCoordinates(user.getStartLatitude(), user.getStartLongitude());
        GlobalCoordinates end = new GlobalCoordinates(user.getDestinationLatitude(), user.getDestinationLongitude());

        GeodeticCalculator geoCalc = new GeodeticCalculator();
        Ellipsoid reference = Ellipsoid.WGS84;
        double distance = geoCalc.calculateGeodeticCurve(reference, start, end).getEllipsoidalDistance() / 1000.0;

        double pricePerKm = "standart".equals(user.getTaxiType()) ? 10000 : 15000;
        double totalPrice = distance * pricePerKm;

        String orderInfo;
        if ("someone_else".equals(user.getRideFor())) {
            orderInfo = String.format("Yo'lovchi: %s (%s)\nMasofa: %.2f km\nNarx: %,.0f so'm\n\nBuyurtma qabul qilindi. Taksi qidirilmoqda...",
                    user.getPassengerName(), user.getPassengerPhone(), distance, totalPrice);
        } else {
            orderInfo = String.format("Masofa: %.2f km\nNarx: %,.0f so'm\n\nBuyurtmangiz qabul qilindi. Taksi qidirilmoqda...", distance, totalPrice);
        }

        if (messageId != null) {
            editMessage(user.getChatId(), messageId, orderInfo);
        } else {
            sendMessage(user.getChatId(), orderInfo);
        }

        simulateTaxiArrival(user);
        orderCache.removeOrder(user.getChatId());
    }

    private void simulateTaxiArrival(User user) {
        Driver driver = driverService.getRandomDriver(user.getTaxiType());
        Executors.newSingleThreadScheduledExecutor().schedule(() -> {
            String carInfo = String.format("Sizga %s rusumli, raqami %s bo'lgan avtomobil yo'lga chiqdi.", driver.getCarModel(), driver.getCarNumber());
            sendMessage(user.getChatId(), carInfo);
            Executors.newSingleThreadScheduledExecutor().schedule(() -> {
                sendMessage(user.getChatId(), "Haydovchi belgilangan manzilga yetib keldi!");
                Executors.newSingleThreadScheduledExecutor().schedule(() -> {
                    user.setState(BotState.AWAITING_RATING);
                    userService.saveUser(user);
                    SendMessage message = new SendMessage(String.valueOf(user.getChatId()), "Safar yakunlandi! Haydovchi xizmatini baholang:");
                    message.setReplyMarkup(keyboardService.getRatingKeyboard());
                    sendMessage(message);
                }, 15, TimeUnit.SECONDS);
            }, 10, TimeUnit.SECONDS);
        }, 5, TimeUnit.SECONDS);
    }

    private void handleRatingCallback(User user, String data, long messageId) {
        String rating = data.split("_")[1];
        editMessage(user.getChatId(), messageId, "Rahmat, siz haydovchiga " + rating + " baho qo'ydingiz!");
        sendMessage(user.getChatId(), "Yangi buyurtma berish uchun /start buyrug'ini bosing.");
        user.setState(BotState.MAIN_MENU);
        userService.saveUser(user);
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return false;
        String cleaned = phoneNumber.replaceAll("[^0-9+]", "");
        return cleaned.startsWith("+998") && cleaned.length() == 13;
    }

    public void sendMessage(SendMessage message) {
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Xabar yuborishda xatolik: {}", e.getMessage());
        }
    }

    public void sendMessage(long chatId, String text) {
        sendMessage(new SendMessage(String.valueOf(chatId), text));
    }

    public void editMessage(EditMessageText message) {
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Xabarni tahrirlashda xatolik: {}", e.getMessage());
        }
    }

    public void editMessage(long chatId, long messageId, String text) {
        EditMessageText message = new EditMessageText();
        message.setChatId(chatId);
        message.setMessageId((int) messageId);
        message.setText(text);
        editMessage(message);
    }

    @Override
    public String getBotUsername() {
        return this.botUsername;
    }
}