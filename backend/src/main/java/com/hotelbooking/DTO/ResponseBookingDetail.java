package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseBookingDetail {

    String id;
    String roomTypeName;
    LocalDateTime checkInPlan;
    LocalDateTime checkOutPlan;
    String guestName;
    String guestEmail;
    String guestPhone;
    String guestIdNumber;
    String status;
    Integer subTotal;
    Integer taxAmount;
    Integer totalAmount;
    LocalDateTime createdAt;
}
