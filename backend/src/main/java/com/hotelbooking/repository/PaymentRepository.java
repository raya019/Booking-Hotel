package com.hotelbooking.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.hotelbooking.entity.Payment;
import com.hotelbooking.entity.enums.StatusPayments;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    Optional<Payment> findByOrderId(String orderId);

    Optional<Payment> findByBooking_Id(String bookingId);

    @Query("""
            SELECT p FROM Payment p
            WHERE p.snapToken IS NOT NULL
            AND p.status = :status
            AND p.snapTokenExpired <= :expiredAt
                    """)
    List<Payment> findByStatusAndSnapTokenNotExpired(LocalDateTime expiredAt,
            StatusPayments status);
}
