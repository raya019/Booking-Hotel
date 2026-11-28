package com.hotelbooking.DTO;

import java.time.LocalDateTime;
import com.hotelbooking.common.annotations.ValidateDateRange;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class RequestBooking {

    @NotBlank
    private String id;

    @NotNull()
    private LocalDateTime checkIn;

    @NotNull()
    private LocalDateTime checkOut;

    @NotBlank
    private String guestName;

    @NotBlank
    @Email
    private String guestEmail;

    @NotBlank
    private String guestPhone;

    @NotBlank
    private String guestIdNumber;
}
