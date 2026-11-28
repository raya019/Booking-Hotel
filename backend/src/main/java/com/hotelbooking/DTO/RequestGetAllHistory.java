package com.hotelbooking.DTO;

import com.hotelbooking.entity.enums.StatusBooking;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RequestGetAllHistory {

    @Min(value = 1)
    @Builder.Default
    private Integer page = 1;

    @Min(value = 1)
    @Builder.Default
    private Integer limit = 10;


    private StatusBooking status;
    // @NotBlank
    // @Pattern(regexp = "^(asc|desc)$",
    // message = "sort must be either asc or desc")
    // private String sort;
}
