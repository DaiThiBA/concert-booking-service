package com.geekup.concertbooking.service;

import com.geekup.concertbooking.dto.request.admin.CreateVoucherRequest;
import com.geekup.concertbooking.dto.request.admin.PublishConcertRequest;
import com.geekup.concertbooking.dto.request.admin.UpdateBookingStatusRequest;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.admin.BookingAdminResponse;
import com.geekup.concertbooking.dto.response.admin.DashboardSummaryResponse;
import com.geekup.concertbooking.dto.response.admin.PublishedConcertResponse;
import com.geekup.concertbooking.dto.response.admin.TicketCategoryAvailabilityResponse;
import com.geekup.concertbooking.entity.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface AdminService {

    DashboardSummaryResponse getDashboardSummary(LocalDate from, LocalDate to, Long concertId);

    Page<BookingAdminResponse> listBookings(String status, Long concertId, Long userId, LocalDate fromDate, LocalDate toDate, Pageable pageable);

    PublishedConcertResponse publishConcert(PublishConcertRequest request);

    TicketCategoryAvailabilityResponse getTicketCategoryAvailability(Long ticketCategoryId);

    Voucher createVoucher(CreateVoucherRequest request);

    BookingResponse updateBookingStatus(Long bookingId, UpdateBookingStatusRequest request);
}
