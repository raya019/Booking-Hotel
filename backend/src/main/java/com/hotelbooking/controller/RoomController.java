package com.hotelbooking.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hotelbooking.DTO.RequestDetailRoom;
import com.hotelbooking.DTO.RequestSearchQuery;
import com.hotelbooking.DTO.ResponseAvaibleRooms;
import com.hotelbooking.DTO.ResponseDetailRoom;
import com.hotelbooking.common.annotations.Pagination;
import com.hotelbooking.common.annotations.ResponseMessage;
import com.hotelbooking.services.RoomService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/rooms/",
        produces = MediaType.APPLICATION_JSON_VALUE)
public class RoomController {

    private final RoomService roomService;

    @ResponseMessage(value = "Success Get Room")
    @GetMapping("{idRoom}")
    public ResponseDetailRoom detailRooms(
            @PathVariable(value = "idRoom") String path) {

        RequestDetailRoom requestDetailRoom = new RequestDetailRoom();
        requestDetailRoom.setIdRoom(path);

        return roomService.detailRoom(requestDetailRoom);
    }

    @Pagination
    @ResponseMessage(value = "Success Get Rooms")
    @GetMapping("search")
    public Page<ResponseAvaibleRooms> searchRooms(
            @ModelAttribute RequestSearchQuery dto) {
        return roomService.searchRooms(dto);
    }

}
