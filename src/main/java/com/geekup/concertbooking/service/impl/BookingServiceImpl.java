package com.geekup.concertbooking.service.impl;

import com.geekup.concertbooking.dto.request.ReserveBookingItem;
import com.geekup.concertbooking.dto.request.ReserveBookingRequest;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.ReservationResult;
import com.geekup.concertbooking.entity.*;
import com.geekup.concertbooking.exception.ApiException;
import com.geekup.concertbooking.exception.ResourceNotFoundException;
import com.geekup.concertbooking.mapper.DtoMapper;
import com.geekup.concertbooking.repository.*;
import com.geekup.concertbooking.service.BookingService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final UserRepository userRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final VoucherRepository voucherRepository;
    private final BookingRepository bookingRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final VoucherUsageRepository voucherUsageRepository;
    private final DtoMapper dtoMapper;

    @Value("${booking.hold-duration-minutes}")
    private int holdDurationMinutes;

    @Override
    @Transactional
    public ReservationResult reserve(ReserveBookingRequest request, String idempotencyKey) {
        if (request.getItems().isEmpty()) {
            throw new ApiException("INVALID_REQUEST", "items must not be empty", HttpStatus.BAD_REQUEST);
        }

        IdempotencyKey existingKey = idempotencyKeyRepository.findByKeyForUpdate(idempotencyKey)
                .orElseGet(() -> idempotencyKeyRepository.save(new IdempotencyKey(idempotencyKey)));

        if (existingKey.getStatus() == IdempotencyKeyStatus.COMPLETED) {
            Booking booking = bookingRepository.findById(existingKey.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking for idempotency key not found"));
            return new ReservationResult(toResponse(booking), true);
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiException("INVALID_REQUEST", "User not found", HttpStatus.BAD_REQUEST));

        Voucher voucher = null;
        if (StringUtils.hasText(request.getVoucherCode())) {
            voucher = voucherRepository.findByCode(request.getVoucherCode())
                    .orElseThrow(() -> new ApiException("VOUCHER_NOT_APPLICABLE", "Voucher not applicable", HttpStatus.BAD_REQUEST));
            if (voucher.getStartDate().isAfter(LocalDateTime.now()) || voucher.getEndDate().isBefore(LocalDateTime.now())) {
                throw new ApiException("VOUCHER_NOT_APPLICABLE", "Voucher not applicable", HttpStatus.BAD_REQUEST);
            }
            voucherUsageRepository.findByVoucherIdAndUserId(voucher.getId(), user.getId())
                    .ifPresent(usage -> {
                        throw new ApiException("VOUCHER_NOT_APPLICABLE", "Voucher not applicable", HttpStatus.BAD_REQUEST);
                    });
        }

        List<TicketCategory> lockedCategories = request.getItems().stream()
                .map(item -> ticketCategoryRepository.findByIdForUpdate(item.getTicketCategoryId())
                        .orElseThrow(() -> new ApiException("INVALID_REQUEST", "Ticket category not found", HttpStatus.BAD_REQUEST)))
                .collect(Collectors.toList());

        for (int i = 0; i < request.getItems().size(); i++) {
            ReserveBookingItem item = request.getItems().get(i);
            TicketCategory category = lockedCategories.get(i);
            if (category.getAvailableQuantity() < item.getQuantity()) {
                throw new ApiException("SOLD_OUT", "Not enough tickets available", HttpStatus.CONFLICT);
            }
            category.increaseHeldQuantity(item.getQuantity());
        }

        if (voucher != null) {
            voucher = voucherRepository.findByIdForUpdate(voucher.getId())
                    .orElseThrow(() -> new ApiException("VOUCHER_NOT_APPLICABLE", "Voucher not applicable", HttpStatus.BAD_REQUEST));
            if (voucher.getUsedCount() >= voucher.getTotalUsageLimit()) {
                throw new ApiException("VOUCHER_EXHAUSTED", "Voucher exhausted", HttpStatus.CONFLICT);
            }
            voucher.setUsedCount(voucher.getUsedCount() + 1);
        }

        Booking booking = Booking.builder()
                .user(user)
                .voucher(voucher)
                .totalAmount(BigDecimal.ZERO)
                .holdExpiresAt(LocalDateTime.now().plusMinutes(holdDurationMinutes))
                .status(BookingStatus.RECEIVED)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (ReserveBookingItem item : request.getItems()) {
            TicketCategory category = lockedCategories.stream()
                    .filter(c -> c.getId().equals(item.getTicketCategoryId()))
                    .findFirst()
                    .orElseThrow();
            BigDecimal itemTotal = category.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            BookingItem bookingItem = new BookingItem();
            bookingItem.setTicketCategory(category);
            bookingItem.setQuantity(item.getQuantity());
            bookingItem.setUnitPrice(category.getPrice());
            booking.addItem(bookingItem);
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (voucher != null) {
            BigDecimal rawDiscount = totalAmount.multiply(voucher.getDiscountPercent()).divide(BigDecimal.valueOf(100));
            discountAmount = rawDiscount.min(voucher.getMaxDiscountAmount());
        }

        booking.setTotalAmount(totalAmount.subtract(discountAmount));
        bookingRepository.save(booking);

        if (voucher != null) {
            voucherUsageRepository.save(new VoucherUsage(null, voucher, user, booking.getId()));
        }

        existingKey.complete(booking.getId());
        idempotencyKeyRepository.save(existingKey);

        return new ReservationResult(toResponse(booking, discountAmount), false);
    }

    @Transactional
    public BookingResponse proceedToPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (booking.getStatus() != BookingStatus.RECEIVED) {
            throw new ApiException("INVALID_REQUEST", "Booking must be in RECEIVED state", HttpStatus.CONFLICT);
        }
        booking.setStatus(BookingStatus.WAITING_FOR_PAYMENT);
        return toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse confirmPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (booking.getStatus() != BookingStatus.WAITING_FOR_PAYMENT) {
            throw new ApiException("INVALID_REQUEST", "Booking must be in WAITING_FOR_PAYMENT state", HttpStatus.CONFLICT);
        }

        for (BookingItem item : booking.getItems()) {
            TicketCategory category = ticketCategoryRepository.findByIdForUpdate(item.getTicketCategory().getId())
                    .orElseThrow(() -> new ApiException("INVALID_REQUEST", "Ticket category not found", HttpStatus.BAD_REQUEST));
            category.decreaseHeldQuantity(item.getQuantity());
            category.increaseConfirmedQuantity(item.getQuantity());
        }

        booking.setStatus(BookingStatus.COMPLETED);
        return toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toResponse(booking);
    }

    private BookingResponse toResponse(Booking booking) {
        return dtoMapper.toBookingResponse(booking, calculateDiscountAmount(booking));
    }

    private BookingResponse toResponse(Booking booking, BigDecimal discountAmount) {
        return dtoMapper.toBookingResponse(booking, discountAmount);
    }

    private BigDecimal calculateDiscountAmount(Booking booking) {
        if (booking.getVoucher() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = booking.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal rawDiscount = total.multiply(booking.getVoucher().getDiscountPercent()).divide(BigDecimal.valueOf(100));
        return rawDiscount.min(booking.getVoucher().getMaxDiscountAmount());
    }

}
