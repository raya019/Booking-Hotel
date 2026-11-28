package com.hotelbooking.DTO;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ApiResponseError<T> {
    private String message;
    private T errors;
}
