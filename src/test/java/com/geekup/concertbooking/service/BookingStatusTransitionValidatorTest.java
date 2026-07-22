package com.geekup.concertbooking.service;

import com.geekup.concertbooking.entity.BookingStatus;
import com.geekup.concertbooking.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingStatusTransitionValidatorTest {

    private final BookingStatusTransitionValidator validator = new BookingStatusTransitionValidator();

    @Test
    void allowsValidTransitionFromReceivedToCompleted() {
        assertDoesNotThrow(() -> validator.validateTransition(BookingStatus.RECEIVED, BookingStatus.COMPLETED));
    }

    @Test
    void rejectsReverseTransitionFromCompletedToReceived() {
        assertThrows(ApiException.class, () -> validator.validateTransition(BookingStatus.COMPLETED, BookingStatus.RECEIVED));
    }
}
