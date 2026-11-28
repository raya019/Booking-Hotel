package com.hotelbooking.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RequestRetryPayment {

    @NotBlank
    private String bookingId;
}
