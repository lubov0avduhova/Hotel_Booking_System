
package com.example.hotel.controller;

import com.example.hotel.dto.HotelDto;
import com.example.hotel.entity.Hotel;
import com.example.hotel.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Hotel> create(@RequestBody HotelDto dto) {
        return ResponseEntity.ok(hotelService.createHotel(dto));
    }

    @GetMapping
    public ResponseEntity<List<Hotel>> list() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }
}
