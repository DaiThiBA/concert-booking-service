package com.geekup.concertbooking.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.geekup.concertbooking.dto.request.admin.CreateVoucherRequest;
import com.geekup.concertbooking.dto.request.admin.PublishConcertRequest;
import com.geekup.concertbooking.dto.request.admin.UpdateBookingStatusRequest;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.admin.BookingAdminResponse;
import com.geekup.concertbooking.dto.response.admin.DashboardSummaryResponse;
import com.geekup.concertbooking.dto.response.admin.PublishedConcertResponse;
import com.geekup.concertbooking.dto.response.admin.TicketCategoryAvailabilityResponse;
import com.geekup.concertbooking.entity.Voucher;
import com.geekup.concertbooking.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "Admin", description = "Admin dashboard, concert publishing, voucher management, and booking administration")
@Validated
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) Long concertId
    ) {
        return ResponseEntity.ok(adminService.getDashboardSummary(from, to, concertId));
    }

    @GetMapping("/bookings")
    public ResponseEntity<Page<BookingAdminResponse>> listBookings(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long concertId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.listBookings(status, concertId, userId, fromDate, toDate, pageable));
    }

    @PostMapping("/concerts")
    public ResponseEntity<PublishedConcertResponse> publishConcert(@Valid @RequestBody PublishConcertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.publishConcert(request));
    }

    @GetMapping("/ticket-categories/{id}/availability")
    public ResponseEntity<TicketCategoryAvailabilityResponse> getTicketCategoryAvailability(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getTicketCategoryAvailability(id));
    }

    @PostMapping("/vouchers")
    public ResponseEntity<Voucher> createVoucher(@Valid @RequestBody CreateVoucherRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createVoucher(request));
    }

    @PatchMapping("/bookings/{id}/status")
    public ResponseEntity<BookingResponse> updateBookingStatus(@PathVariable Long id, @Valid @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(adminService.updateBookingStatus(id, request));
    }
}
