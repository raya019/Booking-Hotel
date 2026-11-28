package com.hotelbooking.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "midtrans")
public record MidtransProperties(
        @NotBlank String serverKey,
        @NotBlank String clientKey,
        boolean isProduction) {
}
