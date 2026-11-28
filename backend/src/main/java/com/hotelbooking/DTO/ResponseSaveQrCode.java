package com.hotelbooking.DTO;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseSaveQrCode {
    String publicPath;
    byte[] imageBytes;
}
