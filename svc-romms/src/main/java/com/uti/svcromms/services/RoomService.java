package com.uti.svcromms.services;

import com.uti.svcromms.dto.AvailabilityResponse;
import com.uti.svcromms.dto.RoomRequest;
import com.uti.svcromms.dto.RoomResponse;

import java.util.List;

public interface RoomService {

    List<RoomResponse> getAllRooms();

    RoomResponse getRoomById(Long id);

    RoomResponse createRoom(RoomRequest request);

    RoomResponse updateAvailability(Long id, Integer availableRooms);

    AvailabilityResponse getRoomAvailability(Long id);
}