package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseRetryPayment {

    String id;
    String bookingId;
    String orderId;
    Integer amount;
    String status;
    String snapToken;
    LocalDateTime snapTokenExpired;
}
