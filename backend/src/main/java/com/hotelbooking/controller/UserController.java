package com.hotelbooking.controller;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hotelbooking.DTO.ResponseUser;
import com.hotelbooking.common.annotations.ResponseMessage;
import com.hotelbooking.entity.User;
import com.hotelbooking.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/user/", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

    private final UserService userService;

    @GetMapping("current")
    @ResponseMessage(value = "Success Get User")
    public ResponseUser current(@AuthenticationPrincipal User user) {
        return userService.current(user);
    }

    @PostMapping("logout")
    @ResponseMessage(value = "Logout Success")
    public void logout(@CookieValue(value = "refreshToken") String cookie) {
        userService.logout(cookie);
    }

}
