package org.example.yandextaxibot.service;

import org.example.yandextaxibot.entity.User;

public interface UserService {
    User findOrCreateUser(long chatId);
    void saveUser(User user);
}