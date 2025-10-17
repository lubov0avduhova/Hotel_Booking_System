
package com.example.hotel.service.impl;

import com.example.hotel.dto.RoomDto;
import com.example.hotel.entity.Hotel;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.HotelRepository;
import com.example.hotel.repository.RoomRepository;
import com.example.hotel.service.RoomService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    private final Set<String> confirmedRequests = ConcurrentHashMap.newKeySet();
    private final Set<Long> temporarilyLockedRooms = ConcurrentHashMap.newKeySet();

    @Override
    public Room createRoom(RoomDto dto) {
        Hotel hotel = hotelRepository.findById(dto.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
        Room room = Room.builder()
                .hotel(hotel)
                .number(dto.getNumber())
                .available(true)
                .timesBooked(0)
                .build();
        return roomRepository.save(room);
    }

    @Override
    public List<Room> getAllAvailableRooms() {
        return roomRepository.findByAvailableTrue();
    }

    @Override
    public List<Room> getRecommendedRooms() {
        return roomRepository.findByAvailableTrue()
                .stream()
                .sorted(Comparator.comparingInt(Room::getTimesBooked)
                        .thenComparing(Room::getId))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean confirmAvailability(Long roomId, String requestId) {
        if (confirmedRequests.contains(requestId)) return true;

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.isAvailable() || temporarilyLockedRooms.contains(roomId)) {
            return false;
        }

        temporarilyLockedRooms.add(roomId);
        confirmedRequests.add(requestId);
        room.setTimesBooked(room.getTimesBooked() + 1);
        roomRepository.save(room);
        log.info("Room {} confirmed for request {}", roomId, requestId);
        return true;
    }

    @Override
    public void releaseRoom(Long roomId, String requestId) {
        temporarilyLockedRooms.remove(roomId);
        confirmedRequests.remove(requestId);
        log.info("Room {} released for request {}", roomId, requestId);
    }
}
