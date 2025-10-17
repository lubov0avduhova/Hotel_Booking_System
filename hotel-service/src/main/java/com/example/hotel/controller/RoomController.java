
package com.example.hotel.controller;

import com.example.hotel.dto.RoomDto;
import com.example.hotel.entity.Room;
import com.example.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Room> create(@RequestBody RoomDto dto) {
        return ResponseEntity.ok(roomService.createRoom(dto));
    }

    @GetMapping
    public ResponseEntity<List<Room>> all() {
        return ResponseEntity.ok(roomService.getAllAvailableRooms());
    }

    @GetMapping("/recommend")
    public ResponseEntity<List<Room>> recommend() {
        return ResponseEntity.ok(roomService.getRecommendedRooms());
    }

    @PostMapping("/{id}/confirm-availability")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> confirm(@PathVariable Long id,
                                        @RequestHeader("X-Request-ID") String requestId) {
        if (roomService.confirmAvailability(id, requestId)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> release(@PathVariable Long id,
                                        @RequestHeader("X-Request-ID") String requestId) {
        roomService.releaseRoom(id, requestId);
        return ResponseEntity.ok().build();
    }
}
