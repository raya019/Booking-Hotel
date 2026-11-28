package com.hotelbooking.repository;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.hotelbooking.DTO.AvailableRoomTypeProjection;
import com.hotelbooking.entity.RoomType;
import com.hotelbooking.entity.enums.StatusRoom;

public interface RoomTypeRepository extends JpaRepository<RoomType, String> {

    @Query(value = """
                SELECT
                    rt.id AS id,
                    rt.name AS name,
                    rt.description AS description,
                    rt.basePrice AS basePrice,
                    rt.capacity AS capacity,
                    rt.facilities AS facilities,
                    rti.coverUrl AS coverUrl,
                    COUNT(r.id) AS avaibleRooms
                FROM RoomType rt
                JOIN rt.room r
                LEFT JOIN rt.roomTypeImage rti
                WHERE r.status = :status
                    AND rt.capacity >= :capacity
                    AND NOT EXISTS (
                        SELECT 1
                        FROM BookingRoom br
                        JOIN br.booking b
                        WHERE br.room = r
                          AND b.status IN (
                          com.hotelbooking.entity.enums.StatusBooking.PENDING,
                          com.hotelbooking.entity.enums.StatusBooking.CONFIRMED
                          )
                          AND b.checkInPlan < :checkOut
                          AND b.checkOutPlan > :checkIn
                    )
                GROUP BY
                    rt.id,
                    rt.name,
                    rt.description,
                    rt.basePrice,
                    rt.capacity,
                    rt.facilities,
                    rti.coverUrl
                HAVING COUNT(r.id) > 0
                ORDER BY rt.basePrice ASC
            """,
            countQuery = """
                        SELECT COUNT(DISTINCT rt.id)
                        FROM RoomType rt
                        JOIN rt.room r
                        WHERE r.status = :status
                          AND rt.capacity >= :capacity
                          AND NOT EXISTS (
                              SELECT 1
                              FROM BookingRoom br
                              JOIN br.booking b
                              WHERE br.room = r
                                AND b.status IN (
                                    com.hotelbooking.entity.enums.StatusBooking.PENDING,
                                    com.hotelbooking.entity.enums.StatusBooking.CONFIRMED
                                )
                                AND b.checkInPlan < :checkOut
                                AND b.checkOutPlan > :checkIn
                          )
                    """)
    Page<AvailableRoomTypeProjection> searchRoomsAvailable(
            @Param("status") StatusRoom status,
            @Param("capacity") Integer capacity,
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut, Pageable pageable);

}
