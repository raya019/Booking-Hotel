package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RequestAvaibleRoom {

    @NotNull()
    @Min(value = 2)
    @Builder.Default
    private Integer capacity = 2;

    @NotNull()
    private LocalDateTime checkIn;

    @NotNull()
    private LocalDateTime checkOut;
}
