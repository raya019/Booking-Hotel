package com.hotelbooking.entity.enums;

import lombok.Getter;

@Getter
public enum StatusBooking {
    PENDING("pending"), CONFIRMED("confirmed"), CANCELLED("cancelled");

    private String alias;

    StatusBooking(String status) {
        this.alias = status;
    }
}
