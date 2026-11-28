package com.hotelbooking.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.hotelbooking.DTO.ResponseUser;
import com.hotelbooking.entity.User;
import com.hotelbooking.helper.RefreshTokenUtil;
import com.hotelbooking.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final RefreshTokenRepository refreshTokenRepository;

    public ResponseUser current(User user) {
        return ResponseUser.builder().id(user.getId()).name(user.getName())
                .email(user.getEmail()).build();
    }

    @Transactional
    public void logout(String cookie) {
        String refreshToken = RefreshTokenUtil.extractRefreshToken(cookie);

        refreshTokenRepository.findByToken(refreshToken).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Unauthorized"));

        refreshTokenRepository.deleteByToken(refreshToken);
    }
}
