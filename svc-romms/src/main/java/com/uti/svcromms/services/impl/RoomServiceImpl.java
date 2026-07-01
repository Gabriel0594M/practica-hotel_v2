package com.uti.svcromms.services.impl;

import com.uti.svcromms.dto.AvailabilityResponse;
import com.uti.svcromms.dto.RoomRequest;
import com.uti.svcromms.dto.RoomResponse;
import com.uti.svcromms.exception.BusinessRuleException;
import com.uti.svcromms.exception.DuplicateResourceException;
import com.uti.svcromms.exception.ResourceNotFoundException;
import com.uti.svcromms.maper.RoomMapper;
import com.uti.svcromms.model.Room;
import com.uti.svcromms.repository.RoomRepository;
import com.uti.svcromms.services.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> getAllRooms() {
        log.info("Listing all rooms");
        return roomRepository.findAll().stream().map(roomMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        log.info("Getting room by id: {}", id);
        return roomMapper.toResponse(findRoomOrThrow(id));
    }

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        log.info("Creating room with roomNumber: {}", request.getRoomNumber());

        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new DuplicateResourceException("El numero de habitacion ya existe: " + request.getRoomNumber());
        }

        validateAvailability(request.getAvailableRooms(), request.getTotalCapacity());

        Room saved = roomRepository.save(roomMapper.toEntity(request));
        return roomMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RoomResponse updateAvailability(Long id, Integer availableRooms) {
        log.info("Updating availability for room id {} to {}", id, availableRooms);
        Room room = findRoomOrThrow(id);

        validateAvailability(availableRooms, room.getTotalCapacity());

        room.setAvailableRooms(availableRooms);
        Room updated = roomRepository.save(room);
        return roomMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getRoomAvailability(Long id) {
        log.info("Getting availability for room id: {}", id);
        return roomMapper.toAvailabilityResponse(findRoomOrThrow(id));
    }

    private Room findRoomOrThrow(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habitacion no encontrada con id: " + id));
    }

    private void validateAvailability(Integer availableRooms, Integer totalCapacity) {
        if (availableRooms < 0) {
            throw new BusinessRuleException("La cantidad de habitaciones disponibles no puede ser negativa");
        }

        if (availableRooms > totalCapacity) {
            throw new BusinessRuleException(
                    "La cantidad de habitaciones disponibles no puede superar la capacidad total"
            );
        }
    }
}