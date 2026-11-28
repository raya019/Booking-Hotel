package com.hotelbooking.entity.enums;

import lombok.Getter;

@Getter
public enum StatusPayments {
    PENDING("pending"), PAID("paid"), FAILED("failed"), REFUNDED("refunded");

    private String alias;

    StatusPayments(String status) {
        this.alias = status;
    }
}
