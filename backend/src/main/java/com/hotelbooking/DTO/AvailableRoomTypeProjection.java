package com.hotelbooking.DTO;

public interface AvailableRoomTypeProjection {

    String getId();

    String getName();

    String getDescription();

    Integer getBasePrice();

    Integer getCapacity();

    String[] getFacilities();

    String getCoverUrl();

    Long getAvaibleRooms();
}
