package com.hotelbooking.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class ApiResponseSuccess<T> {
    private String message;
    private T data;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Object meta;
}
