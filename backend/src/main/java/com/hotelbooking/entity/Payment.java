package com.hotelbooking.entity;

import java.time.LocalDateTime;

import com.hotelbooking.entity.enums.StatusPayments;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payments")
public class Payment extends BaseEntity {

    @Column(nullable = false)
    private Integer amount;

    @Column(name = "method")
    private String methodPayment;

    @Enumerated(EnumType.STRING)
    private StatusPayments status;

    @Column(name = "order_id", unique = true)
    private String orderId;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "snap_token", unique = true)
    private String snapToken;

    @Column(name = "snap_token_expired")
    private LocalDateTime snapTokenExpired;

    @ManyToOne
    @JoinColumn(name = "booking_id", referencedColumnName = "id")
    private Booking booking;
}
