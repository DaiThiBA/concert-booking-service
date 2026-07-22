package com.geekup.concertbooking.mapper;

import com.geekup.concertbooking.dto.response.BookingItemResponse;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.ConcertDetailResponse;
import com.geekup.concertbooking.dto.response.ConcertSummaryResponse;
import com.geekup.concertbooking.dto.response.TicketCategoryResponse;
import com.geekup.concertbooking.entity.Booking;
import com.geekup.concertbooking.entity.BookingItem;
import com.geekup.concertbooking.entity.Concert;
import com.geekup.concertbooking.entity.TicketCategory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DtoMapper {

    public BookingItemResponse toBookingItemResponse(BookingItem item) {
        return new BookingItemResponse(
                item.getTicketCategory().getId(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }

    public BookingResponse toBookingResponse(Booking booking) {
        return toBookingResponse(booking, calculateDiscountAmount(booking));
    }

    public BookingResponse toBookingResponse(Booking booking, BigDecimal discountAmount) {
        List<BookingItemResponse> items = booking.getItems().stream()
                .map(this::toBookingItemResponse)
                .collect(Collectors.toList());

        return new BookingResponse(
                booking.getId(),
                booking.getStatus().name(),
                booking.getTotalAmount(),
                discountAmount,
                booking.getHoldExpiresAt(),
                items
        );
    }

    public ConcertSummaryResponse toConcertSummaryResponse(Concert concert) {
        return new ConcertSummaryResponse(
                concert.getId(),
                concert.getName(),
                concert.getEventTime(),
                concert.getStatus().name()
        );
    }

    public ConcertDetailResponse toConcertDetailResponse(Concert concert) {
        List<TicketCategoryResponse> categories = concert.getTicketCategories().stream()
                .map(this::toTicketCategoryResponse)
                .collect(Collectors.toList());

        return new ConcertDetailResponse(
                concert.getId(),
                concert.getName(),
                concert.getEventTime(),
                concert.getStatus().name(),
                categories
        );
    }

    public TicketCategoryResponse toTicketCategoryResponse(TicketCategory category) {
        return new TicketCategoryResponse(
                category.getId(),
                category.getName(),
                category.getPrice(),
                category.getAvailableQuantity()
        );
    }

    private BigDecimal calculateDiscountAmount(Booking booking) {
        if (booking.getVoucher() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = booking.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal rawDiscount = total.multiply(booking.getVoucher().getDiscountPercent())
                .divide(BigDecimal.valueOf(100));
        return rawDiscount.min(booking.getVoucher().getMaxDiscountAmount());
    }
}
