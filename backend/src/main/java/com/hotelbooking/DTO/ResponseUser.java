package com.hotelbooking.DTO;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ResponseUser {

    String id;
    String name;
    String email;
}
