package com.uti.svcromms.repository;

import com.uti.svcromms.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByRoomNumber(String roomNumber);

    boolean existsByRoomNumberAndIdNot(@Param("roomNumber") String roomNumber, @Param("id") Long id);
}