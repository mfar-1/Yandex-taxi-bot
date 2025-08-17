package org.example.yandextaxibot.mapper;

import org.example.yandextaxibot.dto.OrderDto;
import org.example.yandextaxibot.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mappings({

            @Mapping(target = "startLatitude", source = "dto.startLocation.latitude"),
            @Mapping(target = "startLongitude", source = "dto.startLocation.longitude"),
            @Mapping(target = "destinationLatitude", source = "dto.destination.latitude"),
            @Mapping(target = "destinationLongitude", source = "dto.destination.longitude")

    })
    void updateEntityFromDto(OrderDto dto, @MappingTarget User user);

}