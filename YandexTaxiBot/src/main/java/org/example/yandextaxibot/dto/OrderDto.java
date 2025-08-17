package org.example.yandextaxibot.dto;

import lombok.Data;
import org.telegram.telegrambots.meta.api.objects.Location;

@Data
public class OrderDto {

    private Location startLocation;

    private Location destination;

    private String rideFor;

    private String taxiType;

    private String passengerName;

    private String passengerPhone;

}