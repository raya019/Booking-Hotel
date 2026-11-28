package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseBookingSummary {

    String id;
    String roomTypeName;
    LocalDateTime checkInPlan;
    LocalDateTime checkOutPlan;
    String status;
    Integer totalAmount;
    LocalDateTime createdAt;
}
