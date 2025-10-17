
package com.example.hotel.service;

import com.example.hotel.dto.RoomDto;
import com.example.hotel.entity.Room;

import java.util.List;

public interface RoomService {
    Room createRoom(RoomDto dto);
    List<Room> getAllAvailableRooms();
    List<Room> getRecommendedRooms();
    boolean confirmAvailability(Long roomId, String requestId);
    void releaseRoom(Long roomId, String requestId);
}
