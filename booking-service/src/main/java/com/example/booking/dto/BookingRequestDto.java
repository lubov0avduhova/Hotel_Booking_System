
package com.example.booking.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequestDto {
    private Long roomId;
    private boolean autoSelect;
    private LocalDate startDate;
    private LocalDate endDate;
}
