package com.hotelbooking.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hotelbooking.DTO.RequestBooking;
import com.hotelbooking.DTO.RequestBookingId;
import com.hotelbooking.DTO.RequestGetAllHistory;
import com.hotelbooking.DTO.ResponseBookingDetail;
import com.hotelbooking.DTO.ResponseBookingSummary;
import com.hotelbooking.DTO.ResponseCancelBooking;
import com.hotelbooking.common.annotations.Pagination;
import com.hotelbooking.common.annotations.ResponseMessage;
import com.hotelbooking.entity.User;
import com.hotelbooking.services.BookingService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/bookings",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class BookingController {

    private final BookingService bookingService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseMessage(value = "Booking Success")
    public String booking(@RequestBody RequestBooking dto,
            @AuthenticationPrincipal User user) {
        return bookingService.booking(dto, user);
    }

    @Pagination
    @GetMapping
    @ResponseMessage(value = "Success Get Booking History")
    public Page<ResponseBookingSummary> getAllBookingHistory(
            @ModelAttribute RequestGetAllHistory dto,
            @AuthenticationPrincipal User user) {
        return bookingService.getAllBookingHistory(user, dto);
    }

    @GetMapping("/{id}")
    @ResponseMessage(value = "Success Get Booking")
    public ResponseBookingDetail getDetailBooking(@PathVariable String id,
            @AuthenticationPrincipal User user) {
        RequestBookingId requestBookingId = new RequestBookingId();
        requestBookingId.setIdBooking(id);
        return bookingService.getDetailBooking(requestBookingId, user);
    }

    @PatchMapping("/{id}/cancel")
    @ResponseMessage(value = "Booking Cancelled")
    public ResponseCancelBooking cancelBooking(@PathVariable String id,
            @AuthenticationPrincipal User user) {
        RequestBookingId requestBookingId = new RequestBookingId();
        requestBookingId.setIdBooking(id);
        return bookingService.cancelBooking(requestBookingId, user);
    }
}
