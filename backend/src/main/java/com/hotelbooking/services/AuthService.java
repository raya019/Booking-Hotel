package com.hotelbooking.services;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.hotelbooking.DTO.ResponseLogin;
import com.hotelbooking.common.config.JwtProperties;
import com.hotelbooking.entity.RefreshToken;
import com.hotelbooking.entity.User;
import com.hotelbooking.helper.RefreshTokenUtil;
import com.hotelbooking.repository.RefreshTokenRepository;
import com.hotelbooking.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthService {

    private final JwtProperties jwtProperties;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ObjectMapper mapper;

    public void loginWithGoogle(OAuth2User oauth2User,
            HttpServletResponse res) {
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        String googleId = oauth2User.getAttribute("sub");

        log.info("response google: {}",
                mapper.writeValueAsString(oauth2User.getAttributes()));

        User user = userRepository.findByEmail(email).orElseGet(() -> {

            User newUser = new User();

            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setAuthProvider("google");
            newUser.setGoogleId(googleId);

            return userRepository.save(newUser);
        });

        createAndStoreTokens(res, user);
    }

    public ResponseLogin refreshToken(String req) {

        var token = RefreshTokenUtil.extractRefreshToken(req);

        var userAuthToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Unauthorized"));

        if (userAuthToken.getExpiredAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Unauthorized");
        }

        var accessToken =
                jwtService.generateAccessTokens(userAuthToken.getUser());

        return ResponseLogin.builder().token(accessToken).build();
    }

    private String createAndStoreTokens(HttpServletResponse httpServletResponse,
            User user) {
        var refreshToken = jwtService.generateRefreshTokens(user);
        var accessToken = jwtService.generateAccessTokens(user);

        Long expRefreshToken = jwtProperties.refreshToken();
        LocalDateTime expiredAt =
                LocalDateTime.now().plus(expRefreshToken, ChronoUnit.MILLIS);

        var token = new RefreshToken();
        token.setToken(refreshToken);
        token.setUser(user);
        token.setExpiredAt(expiredAt);
        refreshTokenRepository.save(token);

        var cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(expRefreshToken.intValue());
        httpServletResponse.addCookie(cookie);

        return accessToken;
    }
}
