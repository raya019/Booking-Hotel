package com.hotelbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hotelbooking.entity.BookingRoom;

public interface BookingRoomRepository
        extends JpaRepository<BookingRoom, String> {
}
