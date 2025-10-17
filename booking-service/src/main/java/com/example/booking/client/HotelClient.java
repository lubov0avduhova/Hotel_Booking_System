package com.example.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "hotel-service", url = "${hotel-service.url}")
public interface HotelClient {

    @PostMapping("/api/rooms/{roomId}/confirm-availability")
    boolean confirmRoomAvailability(
            @PathVariable Long roomId,
            @RequestParam("requestId") String requestId,
            @RequestHeader("Authorization") String token
    );

    @PostMapping("/api/rooms/{roomId}/release")
    void releaseRoom(
            @PathVariable Long roomId,
            @RequestParam("requestId") String requestId,
            @RequestHeader("Authorization") String token
    );
}