package com.hotelbooking.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "invoices")
public class Invoice extends BaseEntity {
    @Column(unique = true, nullable = false, name = "invoice_number")
    private String invoiceNumber;

    @Column(nullable = false, name = "total_amount")
    private Integer totalAmount;

    @Column(nullable = false, name = "tax_amount")
    private Integer taxAmount;

    @Column(nullable = false, name = "sub_total")
    private Integer subTotal;

    @Column(name = "pdf_url")
    private String pdfUrl;

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @OneToOne
    @JoinColumn(name = "booking_id", referencedColumnName = "id")
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
}
