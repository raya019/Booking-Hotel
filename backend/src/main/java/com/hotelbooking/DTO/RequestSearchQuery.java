package com.hotelbooking.DTO;

import java.time.LocalDateTime;

import com.hotelbooking.common.annotations.ValidateDateRange;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ValidateDateRange
public class RequestSearchQuery {

    @Min(value = 1)
    @Builder.Default
    private Integer page = 1;

    @Min(value = 1)
    @Builder.Default
    private Integer limit = 10;

    @NotNull()
    private LocalDateTime checkIn;

    @NotNull()
    private LocalDateTime checkOut;

    @NotNull()
    @Min(value = 2)
    @Builder.Default
    private Integer adults = 2;

    @NotNull()
    @Min(value = 0)
    @Builder.Default
    private Integer children = 0;

    public Integer getCapacity() {
        return adults + children;
    }
}
