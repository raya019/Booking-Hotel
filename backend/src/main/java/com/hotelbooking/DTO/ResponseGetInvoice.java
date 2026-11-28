package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseGetInvoice {

    String typeRoom;
    LocalDateTime checkInPlan;
    LocalDateTime checkOutPlan;
    String invoiceNumber;
}
