package com.geekup.concertbooking.service;

import com.geekup.concertbooking.dto.request.ReserveBookingRequest;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.ReservationResult;

public interface BookingService {

    ReservationResult reserve(ReserveBookingRequest request, String idempotencyKey);

    BookingResponse proceedToPayment(Long bookingId);

    BookingResponse confirmPayment(Long bookingId);

    BookingResponse getBooking(Long bookingId);
}
