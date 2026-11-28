package com.hotelbooking.common.annotations.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.hotelbooking.DTO.RequestBooking;
import com.hotelbooking.DTO.RequestSearchQuery;
import com.hotelbooking.common.annotations.ValidateDateRange;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DateRangeValidator
        implements ConstraintValidator<ValidateDateRange, Object> {

    @Override
    public boolean isValid(Object value,
            ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        LocalDateTime checkIn = null;
        LocalDateTime checkOut = null;

        if (value instanceof RequestSearchQuery searchQuery) {
            checkIn = searchQuery.getCheckIn();
            checkOut = searchQuery.getCheckOut();
        } else if (value instanceof RequestBooking bookingRequest) {
            checkIn = bookingRequest.getCheckIn();
            checkOut = bookingRequest.getCheckOut();
        } else {
            return true;
        }

        if (checkIn == null || checkOut == null) {
            return true;
        }

        LocalDate today = LocalDate.now();

        if (checkIn.toLocalDate().isBefore(today)) {
            return false;
        }

        if (checkOut.toLocalDate().isBefore(checkIn.toLocalDate().plusDays(1))) {
            return false;
        }

        return true;
    }

}
