package com.geekup.concertbooking.service;

import com.geekup.concertbooking.dto.request.ReserveBookingItem;
import com.geekup.concertbooking.dto.request.ReserveBookingRequest;
import com.geekup.concertbooking.entity.Concert;
import com.geekup.concertbooking.entity.ConcertStatus;
import com.geekup.concertbooking.entity.IdempotencyKey;
import com.geekup.concertbooking.entity.TicketCategory;
import com.geekup.concertbooking.entity.User;
import com.geekup.concertbooking.exception.ApiException;
import com.geekup.concertbooking.mapper.DtoMapper;
import com.geekup.concertbooking.repository.BookingRepository;
import com.geekup.concertbooking.repository.IdempotencyKeyRepository;
import com.geekup.concertbooking.repository.TicketCategoryRepository;
import com.geekup.concertbooking.repository.UserRepository;
import com.geekup.concertbooking.repository.VoucherRepository;
import com.geekup.concertbooking.repository.VoucherUsageRepository;
import com.geekup.concertbooking.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TicketCategoryRepository ticketCategoryRepository;
    @Mock
    private VoucherRepository voucherRepository;
    @Mock
    private VoucherUsageRepository voucherUsageRepository;
    @Mock
    private IdempotencyKeyRepository idempotencyKeyRepository;
    @Mock
    private DtoMapper dtoMapper;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User user;
    private TicketCategory category;

    @BeforeEach
    void setUp() {
        user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);
        user.setName("Alice");
        user.setEmail("alice@test.com");

        Concert concert = new Concert();
        ReflectionTestUtils.setField(concert, "id", 1L);
        concert.setName("Summer Fest");
        concert.setEventTime(LocalDateTime.now().plusDays(1));
        concert.setStatus(ConcertStatus.PUBLISHED);

        category = new TicketCategory();
        ReflectionTestUtils.setField(category, "id", 10L);
        category.setName("VIP");
        category.setPrice(new BigDecimal("100.00"));
        category.setTotalQuantity(10);
        category.setHeldQuantity(0);
        category.setConfirmedQuantity(0);
        ReflectionTestUtils.setField(category, "concert", concert);

        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        lenient().when(ticketCategoryRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(category));
        lenient().when(idempotencyKeyRepository.findByKeyForUpdate(anyString())).thenReturn(Optional.empty());
        lenient().when(idempotencyKeyRepository.save(any(IdempotencyKey.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void reserve_shouldThrowSoldOut_whenNotEnoughTickets() {
        category.setTotalQuantity(2);
        category.setHeldQuantity(1);
        category.setConfirmedQuantity(0);

        ReserveBookingRequest request = new ReserveBookingRequest(1L, List.of(new ReserveBookingItem(10L, 2)), null);

        ApiException ex = assertThrows(ApiException.class, () -> bookingService.reserve(request, "key-1"));

        assertEquals("SOLD_OUT", ex.getCode());
    }

    @Test
    void reserve_shouldThrow_whenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ReserveBookingRequest request = new ReserveBookingRequest(1L, List.of(new ReserveBookingItem(10L, 1)), null);

        ApiException ex = assertThrows(ApiException.class, () -> bookingService.reserve(request, "key-1"));

        assertEquals("INVALID_REQUEST", ex.getCode());
    }

    @Test
    void reserve_shouldThrow_whenVoucherIsNotApplicable() {
        when(voucherRepository.findByCode("SAVE10")).thenReturn(Optional.empty());

        ReserveBookingRequest request = new ReserveBookingRequest(1L, List.of(new ReserveBookingItem(10L, 1)), "SAVE10");

        ApiException ex = assertThrows(ApiException.class, () -> bookingService.reserve(request, "key-1"));

        assertEquals("VOUCHER_NOT_APPLICABLE", ex.getCode());
    }
}
