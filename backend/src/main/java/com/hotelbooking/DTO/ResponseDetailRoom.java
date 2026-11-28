package com.hotelbooking.DTO;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseDetailRoom {
    String id;
    String name;
    String description;
    Integer basePrice;
    Integer capacity;
    Integer roomSize;
    String bedType;
    String[] facilities;
    String cover;
    String[] images;
}
