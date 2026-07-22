package com.geekup.concertbooking.dto.request.admin;

import com.geekup.concertbooking.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBookingStatusRequest {

    @NotNull(message = "targetStatus is required")
    private BookingStatus targetStatus;
}
