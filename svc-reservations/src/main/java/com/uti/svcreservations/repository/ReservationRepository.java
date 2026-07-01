package com.uti.svcreservations.repository;

import com.uti.svcreservations.model.Reservation;
import com.uti.svcreservations.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByGuestEmail(String guestEmail);

    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.roomId = :roomId AND r.guestEmail = :guestEmail AND r.status = :status")
    boolean existsByRoomIdAndGuestEmailAndStatus(
            @Param("roomId") Long roomId,
            @Param("guestEmail") String guestEmail,
            @Param("status") ReservationStatus status
    );
}