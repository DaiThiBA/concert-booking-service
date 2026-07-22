package com.geekup.concertbooking.service;

import com.geekup.concertbooking.entity.BookingStatus;
import com.geekup.concertbooking.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
public class BookingStatusTransitionValidator {

    private static final Map<BookingStatus, Set<BookingStatus>> ALLOWED_TRANSITIONS = Map.of(
            BookingStatus.RECEIVED, EnumSet.of(BookingStatus.WAITING_FOR_PAYMENT, BookingStatus.CANCELLED, BookingStatus.EXPIRED, BookingStatus.COMPLETED),
            BookingStatus.WAITING_FOR_PAYMENT, EnumSet.of(BookingStatus.COMPLETED, BookingStatus.CANCELLED, BookingStatus.EXPIRED),
            BookingStatus.COMPLETED, EnumSet.noneOf(BookingStatus.class),
            BookingStatus.EXPIRED, EnumSet.noneOf(BookingStatus.class),
            BookingStatus.CANCELLED, EnumSet.noneOf(BookingStatus.class),
            BookingStatus.REFUND_PENDING, EnumSet.of(BookingStatus.REFUNDED),
            BookingStatus.REFUNDED, EnumSet.noneOf(BookingStatus.class)
    );

    public void validateTransition(BookingStatus currentStatus, BookingStatus targetStatus) {
        if (currentStatus == targetStatus) {
            return;
        }

        Set<BookingStatus> allowedTargets = ALLOWED_TRANSITIONS.get(currentStatus);
        if (allowedTargets == null || !allowedTargets.contains(targetStatus)) {
            throw new ApiException("INVALID_TRANSITION", "Invalid booking status transition", HttpStatus.CONFLICT);
        }
    }
}
