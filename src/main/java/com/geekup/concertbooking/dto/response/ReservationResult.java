package com.geekup.concertbooking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResult {

    private BookingResponse bookingResponse;
    private boolean completedDuplicate;
}
