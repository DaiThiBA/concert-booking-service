package com.geekup.concertbooking.controller;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.geekup.concertbooking.dto.request.ReserveBookingRequest;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.ReservationResult;
import com.geekup.concertbooking.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Bookings", description = "Booking reservation and payment flow")
@Validated
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> reserveBooking(
            @Parameter(name = "Idempotency-Key", in = ParameterIn.HEADER, required = true, description = "Unique key to prevent duplicate reservations")
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
            @Valid @RequestBody ReserveBookingRequest request
    ) {
        ReservationResult result = bookingService.reserve(request, idempotencyKey);
        if (result.isCompletedDuplicate()) {
            return ResponseEntity.ok(result.getBookingResponse());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(result.getBookingResponse());
    }

    @PostMapping("/{id}/proceed-to-payment")
    public ResponseEntity<BookingResponse> proceedToPayment(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.proceedToPayment(id));
    }

    @PostMapping("/{id}/confirm-payment")
    public ResponseEntity<BookingResponse> confirmPayment(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirmPayment(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBooking(id));
    }
}
