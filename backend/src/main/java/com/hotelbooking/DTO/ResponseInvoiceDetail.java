package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseInvoiceDetail {

    String qrCode;
    String invoiceNumber;
    LocalDateTime issuedAt;
    String name;
    String room;
    LocalDateTime checkInPlan;
    LocalDateTime checkOutPlan;
    Long betweenDays;
    Integer totalAmount;
    Integer taxAmount;
    Integer subTotal;
    String pdfUrl;
}
