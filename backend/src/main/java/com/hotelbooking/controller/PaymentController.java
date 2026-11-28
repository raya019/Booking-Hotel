package com.hotelbooking.controller;

import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hotelbooking.DTO.RequestGetStatusByBookingId;
import com.hotelbooking.DTO.RequestGetStatusByOrderId;
import com.hotelbooking.DTO.RequestRetryPayment;
import com.hotelbooking.DTO.ResponseGetStatus;
import com.hotelbooking.DTO.ResponseRetryPayment;
import com.hotelbooking.common.annotations.ResponseMessage;
import com.hotelbooking.entity.User;
import com.hotelbooking.services.PaymentService;
import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/payments",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseMessage(value = "Payment Retry Created")
    public ResponseRetryPayment retryPayment(
            @RequestBody RequestRetryPayment request,
            @AuthenticationPrincipal User user) {
        return paymentService.retryPayment(request.getBookingId(), user);
    }

    @GetMapping("/booking/{id}")
    @ResponseMessage(value = "Success Get Payment")
    public ResponseGetStatus getPaymentStatusByBookingId(
            @PathVariable("id") String id) {
        RequestGetStatusByBookingId requestGetPayment =
                new RequestGetStatusByBookingId();
        requestGetPayment.setBookingId(id);
        return paymentService.getPaymentStatusByBookingId(requestGetPayment);
    }

    @GetMapping("/order/{id}")
    @ResponseMessage(value = "Success Get Payment")
    public ResponseGetStatus getPaymentStatusByOrderId(
            @PathVariable("id") String id) {
        RequestGetStatusByOrderId requestGetPayment =
                new RequestGetStatusByOrderId();
        requestGetPayment.setBookingId(id);
        return paymentService.getPaymentStatusByOrderId(requestGetPayment);
    }

    @PatchMapping("/{id}/cancel")
    @ResponseMessage(value = "Payment Cancelled")
    public ResponseGetStatus cancelPayment(@PathVariable String id,
            @AuthenticationPrincipal User user) {
        return paymentService.cancelPayment(id, user);
    }

    @PostMapping(path = "/notification", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> notification(
            @RequestBody Map<String, Object> response) {
        paymentService.notification(response);

        return ResponseEntity.ok("ok");
    }

}
