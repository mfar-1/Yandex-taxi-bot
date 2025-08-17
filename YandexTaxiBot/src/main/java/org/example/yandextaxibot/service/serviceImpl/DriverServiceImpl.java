package org.example.yandextaxibot.service.serviceImpl;

import org.example.yandextaxibot.entity.Driver;
import org.example.yandextaxibot.service.DriverService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Random;

@Service
public class

DriverServiceImpl implements DriverService {

    private final List<String> standartCars = List.of("Matiz", "Nexia 2", "Spark", "Nexia 3", "Cobalt");
    private final List<String> comfortCars = List.of("Kia K5", "Cherry Tiggo 8", "Hyundai Elantra", "BYD Song Plus", "Gentra");

    private final Random random = new Random();

    @Override
    public Driver getRandomDriver(String taxiType) {
        String carModel = "comfort".equals(taxiType)
                ? comfortCars.get(random.nextInt(comfortCars.size()))
                : standartCars.get(random.nextInt(standartCars.size()));

        String carNumber = generateRandomCarNumber();

        return new Driver(carModel, carNumber);
    }

    private String generateRandomCarNumber() {
        String regionCode = String.format("%02d", random.nextInt(95) + 1);

        char firstLetter = (char) ('A' + random.nextInt(26));
        char secondLetter = (char) ('A' + random.nextInt(26));
        char thirdLetter = (char) ('A' + random.nextInt(26));

        String numbers = String.format("%03d", random.nextInt(1000));

        return String.format("%s %c %s %c%c", regionCode, firstLetter, numbers, secondLetter, thirdLetter);
    }
}