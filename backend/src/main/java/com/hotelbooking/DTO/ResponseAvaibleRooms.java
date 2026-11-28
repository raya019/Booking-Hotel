package com.hotelbooking.DTO;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseAvaibleRooms {
    String id;

    String name;

    String description;

    Integer basePrice;

    Integer capacity;

    String[] facilities;

    String coverUrl;

    Long avaibleRooms;
}
