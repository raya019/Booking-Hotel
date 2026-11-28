package com.hotelbooking.services;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.hotelbooking.common.config.JwtProperties;
import com.hotelbooking.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    public String generateAccessTokens(UserDetails userDetails) {
        return buildJwt(userDetails, jwtProperties.accessToken());
    }

    public String generateRefreshTokens(UserDetails userDetails) {
        return buildJwt(userDetails, jwtProperties.refreshToken());
    }

    public Jws<Claims> readJwt(String tokenJWT) {
        return Jwts.parser().verifyWith(decodeSecretKey()).build()
                .parseSignedClaims(tokenJWT);
    }

    private String buildJwt(UserDetails userDetails, Long exp) {
        var user = (User) userDetails;

        return Jwts.builder().subject(user.getId())
                .claim("Email", userDetails.getUsername()).issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + exp))
                .id(UUID.randomUUID().toString()).signWith(decodeSecretKey())
                .compact();
    }

    private SecretKey decodeSecretKey() {
        return Keys.hmacShaKeyFor(
                Decoders.BASE64URL.decode(jwtProperties.secretKey()));
    }
}
