package com.hotelbooking.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.hotelbooking.DTO.AvailableRoomTypeProjection;
import com.hotelbooking.DTO.RequestDetailRoom;
import com.hotelbooking.DTO.RequestSearchQuery;
import com.hotelbooking.DTO.ResponseAvaibleRooms;
import com.hotelbooking.DTO.ResponseDetailRoom;
import com.hotelbooking.entity.Room;
import com.hotelbooking.entity.RoomType;
import com.hotelbooking.entity.enums.StatusRoom;
import com.hotelbooking.helper.Validation;
import com.hotelbooking.repository.RoomRepository;
import com.hotelbooking.repository.RoomTypeRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomTypeRepository roomTypeRepository;
    private final Validation validation;
    private final RoomRepository roomRepository;

    @Transactional(readOnly = true)
    public Page<ResponseAvaibleRooms> searchRooms(RequestSearchQuery dto) {
        validation.validate(dto);

        Pageable pageRequest =
                PageRequest.of(dto.getPage() - 1, dto.getLimit());

        Page<AvailableRoomTypeProjection> rooms = roomTypeRepository
                .searchRoomsAvailable(StatusRoom.AVAILABLE, dto.getCapacity(),
                        dto.getCheckIn(), dto.getCheckOut(), pageRequest);

        return rooms.map(t -> ResponseAvaibleRooms.builder().id(t.getId())
                .name(t.getName()).description(t.getDescription())
                .basePrice(t.getBasePrice()).capacity(t.getCapacity())
                .facilities(t.getFacilities()).coverUrl(t.getCoverUrl())
                .avaibleRooms(t.getAvaibleRooms()).build());
    }

    @Transactional(readOnly = true)
    public ResponseDetailRoom detailRoom(RequestDetailRoom dto) {
        validation.validate(dto);

        RoomType roomType = roomTypeRepository.findById(dto.getIdRoom())
                .or(() -> roomRepository.findById(dto.getIdRoom())
                        .map(Room::getRoomTypes))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room not found"));

        var roomTypeImage = roomType.getRoomTypeImage();

        return ResponseDetailRoom.builder().id(roomType.getId())
                .name(roomType.getName()).description(roomType.getDescription())
                .basePrice(roomType.getBasePrice())
                .capacity(roomType.getCapacity())
                .roomSize(roomType.getRoomSize()).bedType(roomType.getBedType())
                .facilities(roomType.getFacilities())
                .cover(roomTypeImage != null ? roomTypeImage.getCoverUrl()
                        : null)
                .images(roomTypeImage != null ? roomTypeImage.getImageUrls()
                        : new String[0])
                .build();
    }
}
