package com.uti.svcreservations.service.impl;

import com.uti.svcreservations.dto.ReservationRequest;
import com.uti.svcreservations.dto.ReservationResponse;
import com.uti.svcreservations.dto.RoomAvailabilityResponse;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.BusinessRuleException;
import com.uti.svcreservations.exception.ResourceNotFoundException;
import com.uti.svcreservations.mapper.ReservationMapper;
import com.uti.svcreservations.model.Reservation;
import com.uti.svcreservations.model.ReservationStatus;
import com.uti.svcreservations.repository.ReservationRepository;
import com.uti.svcreservations.service.RoomIntegrationService;
import com.uti.svcreservations.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final RoomIntegrationService roomIntegrationService;

    @Override
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        validateDates(request);

        if (reservationRepository.existsByRoomIdAndGuestEmailAndStatus(
                request.getRoomId(),
                request.getGuestEmail(),
                ReservationStatus.ACTIVE)) {
            throw new BusinessRuleException("El huesped ya tiene una reserva ACTIVA para esta habitacion");
        }

        RoomAvailabilityResponse availability = roomIntegrationService.fetchRoomAvailability(request.getRoomId());
        if (availability == null || Boolean.FALSE.equals(availability.getAvailable()) || availability.getAvailableRooms() == null || availability.getAvailableRooms() <= 0) {
            throw new BusinessRuleException("La habitacion no esta disponible");
        }

        RoomResponse updatedRoom = roomIntegrationService.updateRoomAvailability(
            request.getRoomId(),
            availability.getAvailableRooms() - 1
        );

        Reservation saved = reservationRepository.save(reservationMapper.toEntity(request));
        return reservationMapper.toResponseWithRoomData(saved, updatedRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationOrThrow(id);
        RoomResponse roomResponse = roomIntegrationService.fetchRoomByIdWithRestTemplate(reservation.getRoomId());
        return reservationMapper.toResponseWithRoomData(reservation, roomResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByGuestEmail(String email) {
        return reservationRepository.findByGuestEmail(email).stream().map(reservation -> {
            RoomResponse roomResponse = roomIntegrationService.fetchRoomByIdWithWebClientForList(reservation.getRoomId());
            return reservationMapper.toResponseWithRoomData(reservation, roomResponse);
        }).toList();
    }

    @Override
    @Transactional
    public ReservationResponse checkout(Long id) {
        Reservation reservation = findReservationOrThrow(id);

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new BusinessRuleException("Solo las reservas ACTIVAS pueden registrar checkout");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updated = reservationRepository.save(reservation);

        RoomAvailabilityResponse availability = roomIntegrationService.fetchRoomAvailability(updated.getRoomId());
        int nextAvailableRooms = (availability == null || availability.getAvailableRooms() == null)
                ? 1
                : availability.getAvailableRooms() + 1;
        RoomResponse roomResponse = roomIntegrationService.updateRoomAvailability(updated.getRoomId(), nextAvailableRooms);

        return reservationMapper.toResponseWithRoomData(updated, roomResponse);
    }

    private Reservation findReservationOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id: " + id));
    }

    private void validateDates(ReservationRequest request) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new BusinessRuleException("La fecha de check-out debe ser posterior a la fecha de check-in");
        }
    }
}