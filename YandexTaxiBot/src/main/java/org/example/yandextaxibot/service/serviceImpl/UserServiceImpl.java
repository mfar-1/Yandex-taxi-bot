package org.example.yandextaxibot.service.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.example.yandextaxibot.entity.User;
import org.example.yandextaxibot.repository.UserRepository;
import org.example.yandextaxibot.service.UserService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User findOrCreateUser(long chatId) {
        return userRepository.findById(chatId).orElseGet(() -> {
            User newUser = new User();
            newUser.setChatId(chatId);
            return userRepository.save(newUser);
        });
    }

    @Override
    public void saveUser(User user) {
        userRepository.save(user);
    }
}