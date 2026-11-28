package com.hotelbooking.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.User;
import com.hotelbooking.entity.enums.StatusBooking;

public interface BookingRepository extends JpaRepository<Booking, String> {

    Page<Booking> findAllByUser(User user, Pageable pageable);

    Page<Booking> findAllByUserAndStatus(User user, StatusBooking status,
            Pageable pageable);

    Optional<Booking> findByIdAndUser(String id, User user);
}
