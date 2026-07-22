package com.geekup.concertbooking.service;

import com.geekup.concertbooking.dto.request.ReserveBookingItem;
import com.geekup.concertbooking.dto.request.ReserveBookingRequest;
import com.geekup.concertbooking.dto.response.ReservationResult;
import com.geekup.concertbooking.entity.Concert;
import com.geekup.concertbooking.entity.ConcertStatus;
import com.geekup.concertbooking.entity.TicketCategory;
import com.geekup.concertbooking.entity.User;
import com.geekup.concertbooking.exception.ApiException;
import com.geekup.concertbooking.repository.ConcertRepository;
import com.geekup.concertbooking.repository.TicketCategoryRepository;
import com.geekup.concertbooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BookingConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private TicketCategoryRepository ticketCategoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConcertRepository concertRepository;

    private Long ticketCategoryId;
    private Long userId;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setName("Concurrent User");
        user.setEmail("concurrent-user-" + System.nanoTime() + "@test.com");
        User savedUser = userRepository.save(user);
        userId = savedUser.getId();

        Concert concert = new Concert();
        concert.setName("Concurrency Test Concert");
        concert.setEventTime(LocalDateTime.now().plusDays(1));
        concert.setStatus(ConcertStatus.PUBLISHED);

        TicketCategory category = new TicketCategory();
        ReflectionTestUtils.setField(category, "name", "VIP");
        ReflectionTestUtils.setField(category, "price", new BigDecimal("100.00"));
        ReflectionTestUtils.setField(category, "totalQuantity", 1);
        ReflectionTestUtils.setField(category, "heldQuantity", 0);
        ReflectionTestUtils.setField(category, "confirmedQuantity", 0);

        concert.addTicketCategory(category);
        Concert savedConcert = concertRepository.save(concert);
        ticketCategoryId = savedConcert.getTicketCategories().get(0).getId();
    }

    @Test
    void should_not_oversell_when_concurrent_booking_happens() throws Exception {
        int threadCount = 10;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Result>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            futures.add(executorService.submit((Callable<Result>) () -> {
                readyLatch.countDown();
                startLatch.await(30, TimeUnit.SECONDS);

                ReserveBookingRequest request = new ReserveBookingRequest();
                request.setUserId(userId);
                request.setItems(List.of(new ReserveBookingItem(ticketCategoryId, 1)));

                try {
                    ReservationResult result = reserveWithRetry(request, "concurrency-test-" + index + "-" + System.nanoTime());
                    return new Result(true, result);
                } catch (ApiException ex) {
                    return new Result(false, ex);
                }
            }));
        }

        assertTrue(readyLatch.await(10, TimeUnit.SECONDS), "Threads did not start in time");
        startLatch.countDown();

        int successCount = 0;
        int failedCount = 0;
        for (Future<Result> future : futures) {
            Result result = future.get(30, TimeUnit.SECONDS);
            if (result.success) {
                successCount++;
            } else {
                failedCount++;
            }
        }

        executorService.shutdown();
        assertTrue(executorService.awaitTermination(10, TimeUnit.SECONDS));

        System.out.println("Concurrent booking result:");
        System.out.println("SUCCESS = " + successCount);
        System.out.println("FAILED = " + failedCount);

        assertEquals(1, successCount, "Exactly one reservation should succeed");
        assertEquals(9, failedCount, "The other reservations should fail with SOLD_OUT");

        TicketCategory category = ticketCategoryRepository.findById(ticketCategoryId)
                .orElseThrow(() -> new AssertionError("Ticket category should exist"));

        System.out.println("Ticket category:");
        System.out.println("totalQuantity = " + category.getTotalQuantity());
        System.out.println("heldQuantity = " + category.getHeldQuantity());
        System.out.println("confirmedQuantity = " + category.getConfirmedQuantity());

        assertEquals(1, category.getHeldQuantity(), "Only one ticket should remain held");
        assertEquals(0, category.getConfirmedQuantity(), "No ticket should be confirmed yet");
        assertTrue(category.getHeldQuantity() + category.getConfirmedQuantity() <= category.getTotalQuantity(),
                "Held + confirmed quantities should not exceed total quantity");
    }

    private ReservationResult reserveWithRetry(ReserveBookingRequest request, String idempotencyKey) {
        int attempts = 0;
        while (attempts < 5) {
            try {
                return bookingService.reserve(request, idempotencyKey);
            } catch (CannotAcquireLockException ex) {
                attempts++;
                if (attempts >= 5) {
                    throw ex;
                }
                try {
                    Thread.sleep(100L * attempts);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(interruptedException);
                }
            }
        }
        throw new IllegalStateException("Unreachable");
    }

    private record Result(boolean success, Object value) {
    }
}
