package org.example.yandextaxibot.service;

import org.example.yandextaxibot.dto.OrderDto;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderCache {

    private final Map<Long, OrderDto> orderCache = new ConcurrentHashMap<>();

    public OrderDto getOrCreateOrder(long chatId) {
        return orderCache.computeIfAbsent(chatId, k -> new OrderDto());
    }

    public void removeOrder(long chatId) {
        orderCache.remove(chatId);
    }
}