package com.hotelbooking.helper;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RefreshTokenUtil {
    public static String extractRefreshToken(String cookies) {

        if (cookies == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Unauthorized");
        }

        return cookies;

        // return Arrays.stream(cookies)
        // .filter(cookie -> "refreshToken".equals(cookie.getName()))
        // .map(Cookie::getValue)
        // .findFirst()
        // .orElseThrow(() -> new ResponseStatusException(
        // HttpStatus.UNAUTHORIZED,
        // "Unauthorized"));
    }
}
