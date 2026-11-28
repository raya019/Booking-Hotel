package com.hotelbooking.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hotelbooking.entity.Invoice;
import com.hotelbooking.entity.User;

public interface InvoiceRepository extends JpaRepository<Invoice, String> {

    Optional<Invoice> findByPdfUrl(String path);

    Optional<Invoice> findByBooking_Id(String bookingId);

    Page<Invoice> findAllByUser(User user, Pageable pageable);
}
