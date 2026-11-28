package com.hotelbooking.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.hotelbooking.entity.enums.StatusBooking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "bookings")
public class Booking extends BaseEntity {

    @Column(nullable = false)
    private String guestName;

    private String guestEmail;

    private String guestPhone;

    private String guestIdNumber;

    @Column(nullable = false, name = "room_type_name")
    private String roomTypeName;

    @Column(nullable = false, name = "check_in_plan")
    private LocalDateTime checkInPlan;

    @Column(nullable = false, name = "check_out_plan")
    private LocalDateTime checkOutPlan;

    @Enumerated(EnumType.STRING)
    private StatusBooking status;

    @Column(nullable = false, name = "total_amount")
    private Integer totalAmount;

    @Column(nullable = false, name = "tax_amount")
    private Integer taxAmount;

    @Column(nullable = false, name = "sub_total")
    private Integer subTotal;

    @Column(unique = true)
    private String qrCode;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @OneToMany(mappedBy = "booking")
    private List<BookingRoom> bookingRoom;

    @OneToMany(mappedBy = "booking")
    private List<Payment> payment;

    @OneToOne(mappedBy = "booking")
    private Invoice invoice;
}
