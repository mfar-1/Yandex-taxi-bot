package org.example.yandextaxibot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.yandextaxibot.enums.BotState;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    private Long chatId;

    private BotState state = BotState.START;
    private String phoneNumber;
    private String fullName;

    private Double startLatitude;
    private Double startLongitude;
    private Double destinationLatitude;
    private Double destinationLongitude;

    private String rideFor;
    private String taxiType;
    private String passengerName;
    private String passengerPhone;

}