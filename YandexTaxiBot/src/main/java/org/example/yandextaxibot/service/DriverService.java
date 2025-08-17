package org.example.yandextaxibot.service;

import org.example.yandextaxibot.entity.Driver;

public interface DriverService {
    Driver getRandomDriver(String taxiType);
}