
package com.example.hotel.service;

import com.example.hotel.dto.HotelDto;
import com.example.hotel.entity.Hotel;

import java.util.List;

public interface HotelService {
    Hotel createHotel(HotelDto dto);
    List<Hotel> getAllHotels();
}
