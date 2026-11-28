package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseGetStatus {

    String id;
    String bookingId;
    String orderId;
    Integer amount;
    String method;
    String status;
    LocalDateTime paidAt;
}
