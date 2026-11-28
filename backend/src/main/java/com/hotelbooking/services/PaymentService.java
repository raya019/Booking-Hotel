package com.hotelbooking.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.hotelbooking.DTO.RequestGetStatusByBookingId;
import com.hotelbooking.DTO.RequestGetStatusByOrderId;
import com.hotelbooking.DTO.ResponseGetStatus;
import com.hotelbooking.DTO.ResponseRetryPayment;
import com.hotelbooking.common.PaymentGateway;
import com.hotelbooking.common.config.MidtransProperties;
import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.Payment;
import com.hotelbooking.entity.User;
import com.hotelbooking.entity.enums.StatusBooking;
import com.hotelbooking.entity.enums.StatusPayments;
import com.hotelbooking.helper.MidtransUtil;
import com.hotelbooking.helper.Validation;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final MidtransProperties midtransProperties;
    private final InvoiceService invoiceService;
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final Validation validation;
    private final PaymentGateway paymentGateway;

    @Transactional
    public ResponseRetryPayment retryPayment(String bookingId, User user) {
        Booking booking =
                bookingRepository.findByIdAndUser(bookingId, user).orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Booking not found"));
        return getActivePayment(booking);
    }

    @Transactional(readOnly = true)
    public ResponseGetStatus getPaymentStatusByBookingId(
            RequestGetStatusByBookingId dto) {
        validation.validate(dto);

        Payment payment = paymentRepository.findByBooking_Id(dto.getBookingId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        return toPaymentStatus(payment);
    }

    @Transactional(readOnly = true)
    public ResponseGetStatus getPaymentStatusByOrderId(
            RequestGetStatusByOrderId dto) {
        validation.validate(dto);

        Payment payment =
                paymentRepository.findByOrderId(dto.getBookingId()).orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Payment not found"));

        return toPaymentStatus(payment);
    }

    @Transactional
    public ResponseGetStatus cancelPayment(String paymentId, User user) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Payment not found"));
        if (!payment.getBooking().getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Payment not found");
        }
        return cancelPayment(payment);
    }

    /**
     * Midtrans pending payments are cancelled. Paid payments use Midtrans' refund operation and the
     * corresponding booking is cancelled as well.
     */
    private ResponseGetStatus cancelPayment(Payment payment) {
        Booking booking = payment.getBooking();

        if (payment.getStatus() == StatusPayments.PENDING) {
            paymentGateway.cancelTransaction(payment.getOrderId());
            payment.setStatus(StatusPayments.FAILED);
            // A user may still retry this booking with a new payment order.
            if (booking.getStatus() != StatusBooking.CANCELLED) {
                booking.setStatus(StatusBooking.PENDING);
            }
        } else if (payment.getStatus() == StatusPayments.PAID) {
            paymentGateway.refundTransaction(payment.getOrderId());
            payment.setStatus(StatusPayments.REFUNDED);
            booking.setStatus(StatusBooking.CANCELLED);
        } else {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only pending or paid payments can be cancelled");
        }

        paymentRepository.save(payment);
        bookingRepository.save(booking);
        return toPaymentStatus(payment);
    }

    @Transactional
    public void notification(Map<String, Object> response) {
        if (response == null || response.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Notification body is required");
        }

        String orderId = (String) response.get("order_id");
        if (orderId == null || orderId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Order ID is required");
        }

        JSONObject transactionResult = paymentGateway.checkTransaction(orderId);
        String transactionStatus =
                transactionResult.optString("transaction_status");
        String statusCode = transactionResult.optString("status_code");
        String grossAmount = transactionResult.optString("gross_amount");
        String paymentType = transactionResult.optString("payment_type", null);
        String signatureKey = transactionResult.optString("signature_key");

        boolean validSignature =
                MidtransUtil.verifySignature(orderId, statusCode, grossAmount,
                        midtransProperties.serverKey(), signatureKey);
        if (!validSignature) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid signature key");
        }

        Payment payment = paymentRepository.findByOrderId(orderId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Payment not found"));
        Booking booking = payment.getBooking();

        // A manually cancelled booking must never become confirmed from a late
        // gateway notification.
        if (booking.getStatus() == StatusBooking.CANCELLED) {
            return;
        }

        payment.setMethodPayment(paymentType);
        switch (transactionStatus) {
            case "capture" -> {
                if ("accept"
                        .equals(transactionResult.optString("fraud_status"))) {
                    confirmPayment(payment, booking);
                }
            }
            case "settlement" -> confirmPayment(payment, booking);
            case "cancel", "deny", "expire" -> {
                payment.setStatus(StatusPayments.FAILED);
                // Failed/expired payment is retryable. Only an explicit booking
                // cancellation changes the booking status to CANCELLED.
                booking.setStatus(StatusBooking.PENDING);
            }
            case "pending" -> {
                payment.setStatus(StatusPayments.PENDING);
                booking.setStatus(StatusBooking.PENDING);
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported transaction status: " + transactionStatus);
        }

        paymentRepository.save(payment);
        bookingRepository.save(booking);
    }

    private ResponseRetryPayment getActivePayment(Booking booking) {
        if (booking.getStatus() != StatusBooking.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only pending bookings can be paid");
        }

        Payment latestPayment =
                paymentRepository.findByBooking_Id(booking.getId()).orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Payment not found"));

        if (!hasValidSnapToken(latestPayment)) {
            throw new ResponseStatusException(HttpStatus.GONE, "Token expired");
        }

        return toRetryPaymentResponse(latestPayment);
    }

    /** Deletes expired pending payment records at most one minute after expiry. */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void clearExpiredSnapTokens() {
        List<Payment> expiredPayments =
                paymentRepository.findByStatusAndSnapTokenNotExpired(
                        LocalDateTime.now(), StatusPayments.PENDING);

        paymentRepository.deleteAll(expiredPayments);
    }

    private boolean hasValidSnapToken(Payment payment) {
        return payment != null && payment.getStatus() == StatusPayments.PENDING
                && payment.getSnapToken() != null
                && !payment.getSnapToken().isBlank()
                && payment.getSnapTokenExpired() != null
                && payment.getSnapTokenExpired().isAfter(LocalDateTime.now());
    }

    private ResponseRetryPayment toRetryPaymentResponse(Payment payment) {
        return ResponseRetryPayment.builder().id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .orderId(payment.getOrderId()).amount(payment.getAmount())
                .status(payment.getStatus().getAlias())
                .snapToken(payment.getSnapToken())
                .snapTokenExpired(payment.getSnapTokenExpired()).build();
    }

    private ResponseGetStatus toPaymentStatus(Payment payment) {
        return ResponseGetStatus.builder().id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .orderId(payment.getOrderId()).amount(payment.getAmount())
                .method(payment.getMethodPayment())
                .status(payment.getStatus().getAlias())
                .paidAt(payment.getPaidAt()).build();
    }

    private void confirmPayment(Payment payment, Booking booking) {
        if (payment.getStatus() == StatusPayments.PAID) {
            return;
        }

        try {
            payment.setStatus(StatusPayments.PAID);
            payment.setPaidAt(LocalDateTime.now());
            booking.setStatus(StatusBooking.CONFIRMED);
            if (booking.getInvoice() == null) {
                invoiceService.generateAndSaveInvoice(booking);
            }
        }
        catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());
        }
    }
}
