package com.hotelbooking.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hotelbooking.DTO.ResponseLogin;
import com.hotelbooking.common.annotations.ResponseMessage;
import com.hotelbooking.services.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/auth/", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final AuthService authService;

    @PostMapping(path = "refreshToken")
    @ResponseMessage(value = "Refresh Token Success")
    public ResponseLogin refreshToken(
            @CookieValue(name = "refreshToken") String cookie) {
        return authService.refreshToken(cookie);
    }
}
