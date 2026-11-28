package com.hotelbooking.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.hotelbooking.entity.Room;

public interface RoomRepository extends JpaRepository<Room, String> {

    @Query("""
            SELECT r
            FROM Room r
            WHERE (r.roomTypes.id = :roomId OR r.id = :roomId)
              AND r.status = com.hotelbooking.entity.enums.StatusRoom.AVAILABLE
              AND NOT EXISTS (
                  SELECT 1
                  FROM BookingRoom br
                  JOIN br.booking b
                  WHERE br.room.id = r.id
                    AND b.status IN (
                      com.hotelbooking.entity.enums.StatusBooking.PENDING,
                      com.hotelbooking.entity.enums.StatusBooking.CONFIRMED
                    )
                    AND b.checkInPlan < :checkOut
                    AND b.checkOutPlan > :checkIn
              )
            """)
    List<Room> findAvailableRooms(@Param("roomId") String roomId,
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut);

}
