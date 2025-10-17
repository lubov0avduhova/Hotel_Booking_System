package com.example.booking.service;

import com.example.booking.client.HotelClient;
import com.example.booking.dto.BookingRequest;
import com.example.booking.dto.BookingResponse;
import com.example.booking.exception.BookingException;
import com.example.booking.exception.ResourceNotFoundException;
import com.example.booking.mapper.BookingMapper;
import com.example.booking.model.Booking;
import com.example.booking.model.BookingStatus;
import com.example.booking.model.User;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.UserRepository;
import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final HotelClient hotelClient;

    @Transactional
    public BookingResponse createBooking(BookingRequest request, String token) {
        log.debug("Начало создания бронирования: {}", request);

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Текущий пользователь: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("Пользователь не найден: {}", username);
                    return new UsernameNotFoundException("User not found");
                });

        String requestId = UUID.randomUUID().toString();
        log.debug("Сгенерирован requestId: {}", requestId);

        try {
            log.debug("Проверка доступности номера: roomId={}, requestId={}",
                    request.getRoomId(), requestId);

            boolean isAvailable = hotelClient.confirmRoomAvailability(
                    request.getRoomId(),
                    requestId,
                    "Bearer " + token
            );

            if (!isAvailable) {
                log.warn("Номер недоступен для бронирования: roomId={}", request.getRoomId());
                throw new BookingException("Room is not available for the selected dates");
            }

            log.debug("Создание бронирования для пользователя: {}", username);
            Booking booking = Booking.builder()
                    .user(user)
                    .roomId(request.getRoomId())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .status(BookingStatus.CONFIRMED)
                    .requestId(requestId)
                    .build();

            Booking savedBooking = bookingRepository.save(booking);
            log.info("Бронирование успешно создано: id={}, roomId={}, dates={} - {}",
                    savedBooking.getId(),
                    savedBooking.getRoomId(),
                    savedBooking.getStartDate(),
                    savedBooking.getEndDate());

            return bookingMapper.toDto(savedBooking);

        } catch (FeignException e) {
            log.error("Ошибка при создании бронирования: {}", e.getMessage());
            log.debug("Освобождение номера после ошибки: roomId={}, requestId={}",
                    request.getRoomId(), requestId);

            try {
                hotelClient.releaseRoom(request.getRoomId(), requestId, "Bearer " + token);
            } catch (Exception ex) {
                log.error("Ошибка при освобождении номера: {}", ex.getMessage());
            }

            throw new BookingException("Failed to create booking: " + e.getMessage());
        }
    }

    public List<BookingResponse> getUserBookings() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Получение списка бронирований для пользователя: {}", username);
        return bookingRepository.findByUserUsername(username).stream()
                .map(bookingMapper::toDto)
                .toList();
    }

    public BookingResponse getBooking(Long id) {
        log.debug("Получение бронирования по ID: {}", id);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return bookingRepository.findByIdAndUserUsername(id, username)
                .map(booking -> {
                    log.debug("Найдено бронирование: {}", booking);
                    return bookingMapper.toDto(booking);
                })
                .orElseThrow(() -> {
                    log.error("Бронирование не найдено: id={}, user={}", id, username);
                    return new ResourceNotFoundException("Booking not found");
                });
    }

    @Transactional
    public void cancelBooking(Long id) {
        log.debug("Отмена бронирования: id={}", id);

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Текущий пользователь: {}", username);

        Booking booking = bookingRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> {
                    log.error("Бронирование не найдено: id={}, user={}", id, username);
                    return new ResourceNotFoundException("Booking not found");
                });

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            log.warn("Попытка отменить уже отмененное бронирование: id={}", id);
            throw new BookingException("Booking is already cancelled");
        }

        log.debug("Освобождение номера: roomId={}, requestId={}",
                booking.getRoomId(), booking.getRequestId());

        try {
            hotelClient.releaseRoom(
                    booking.getRoomId(),
                    booking.getRequestId(),
                    "Bearer " + SecurityContextHolder.getContext().getAuthentication().getCredentials()
            );
        } catch (Exception e) {
            log.error("Ошибка при освобождении номера: {}", e.getMessage());
            // Продолжаем отмену бронирования даже если не удалось освободить номер
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        log.info("Бронирование отменено: id={}", id);
    }
}