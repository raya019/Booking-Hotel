package com.hotelbooking.common;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.hotelbooking.DTO.ApiResponseError;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalErrors {

        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ApiResponseError<Map<String, Set<String>>>> constraintViolationException(
                        ConstraintViolationException exception) {

                Map<String, Set<String>> error = new HashMap<>();
                exception.getConstraintViolations()
                                .forEach(value -> error.put(String.valueOf(
                                                value.getPropertyPath()),
                                                Set.of(value.getMessage())));

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponseError
                                                .<Map<String, Set<String>>> builder()
                                                .errors(error)
                                                .message("Validation Failed")
                                                .build());
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ApiResponseError<String>> responseStatusException(
                        ResponseStatusException exception) {
                return ResponseEntity.status(exception.getStatusCode())
                                .body(ApiResponseError.<String> builder()
                                                .errors(exception.getReason())
                                                .build());
        }

        @ExceptionHandler(UsernameNotFoundException.class)
        public ResponseEntity<ApiResponseError<String>> usernameNotFound(
                        UsernameNotFoundException exception) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(ApiResponseError.<String> builder()
                                                .errors(exception.getMessage())
                                                .build());
        }

        @ExceptionHandler(ExpiredJwtException.class)
        public ResponseEntity<ApiResponseError<String>> expiredJetException(
                        ExpiredJwtException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponseError.<String> builder()
                                                .errors(e.getMessage())
                                                .build());
        }

        @ExceptionHandler(JwtException.class)
        public ResponseEntity<ApiResponseError<String>> jwtException(
                        JwtException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponseError.<String> builder()
                                                .errors("invalid token")
                                                .build());
        }

        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ApiResponseError<String>> authException() {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponseError.<String> builder()
                                                .errors("invalid token")
                                                .build());
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponseError<String>> accessDeniedException() {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponseError.<String> builder()
                                                .errors("access denied")
                                                .build());
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiResponseError<String>> illegalArgumentException(
                        IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponseError.<String> builder()
                                                .errors(e.getMessage())
                                                .build());
        }
}
