package com.geekup.concertbooking.service;

import com.geekup.concertbooking.dto.request.admin.UpdateBookingStatusRequest;
import com.geekup.concertbooking.entity.Booking;
import com.geekup.concertbooking.entity.BookingStatus;
import com.geekup.concertbooking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduledBookingReleaseService {

    private final BookingRepository bookingRepository;
    private final AdminService adminService;

    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void expireExpiredBookings() {
        List<Booking> bookings = bookingRepository.findAll().stream()
                .filter(booking -> (booking.getStatus() == BookingStatus.RECEIVED || booking.getStatus() == BookingStatus.WAITING_FOR_PAYMENT)
                        && booking.getHoldExpiresAt().isBefore(LocalDateTime.now()))
                .toList();

        for (Booking booking : bookings) {
            UpdateBookingStatusRequest request = new UpdateBookingStatusRequest();
            request.setTargetStatus(BookingStatus.EXPIRED);
            adminService.updateBookingStatus(booking.getId(), request);
        }
    }
}
