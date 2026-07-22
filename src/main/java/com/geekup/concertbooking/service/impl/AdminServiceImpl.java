package com.geekup.concertbooking.service.impl;

import com.geekup.concertbooking.dto.request.admin.CreateVoucherRequest;
import com.geekup.concertbooking.dto.request.admin.PublishConcertRequest;
import com.geekup.concertbooking.dto.request.admin.UpdateBookingStatusRequest;
import com.geekup.concertbooking.dto.response.BookingResponse;
import com.geekup.concertbooking.dto.response.admin.BookingAdminResponse;
import com.geekup.concertbooking.dto.response.admin.DashboardSummaryResponse;
import com.geekup.concertbooking.dto.response.admin.PublishedConcertResponse;
import com.geekup.concertbooking.dto.response.admin.PublishedTicketCategoryResponse;
import com.geekup.concertbooking.dto.response.admin.RevenueByConcertResponse;
import com.geekup.concertbooking.dto.response.admin.TicketCategoryAvailabilityResponse;
import com.geekup.concertbooking.entity.Booking;
import com.geekup.concertbooking.entity.BookingItem;
import com.geekup.concertbooking.entity.BookingStatus;
import com.geekup.concertbooking.entity.Concert;
import com.geekup.concertbooking.entity.ConcertStatus;
import com.geekup.concertbooking.entity.TicketCategory;
import com.geekup.concertbooking.entity.Voucher;
import com.geekup.concertbooking.entity.VoucherUsage;
import com.geekup.concertbooking.exception.ApiException;
import com.geekup.concertbooking.exception.ResourceNotFoundException;
import com.geekup.concertbooking.mapper.DtoMapper;
import com.geekup.concertbooking.repository.BookingRepository;
import com.geekup.concertbooking.repository.ConcertRepository;
import com.geekup.concertbooking.repository.TicketCategoryRepository;
import com.geekup.concertbooking.repository.VoucherRepository;
import com.geekup.concertbooking.repository.VoucherUsageRepository;
import com.geekup.concertbooking.service.AdminService;
import com.geekup.concertbooking.service.BookingStatusTransitionValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final BookingRepository bookingRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final VoucherRepository voucherRepository;
    private final VoucherUsageRepository voucherUsageRepository;
    private final ConcertRepository concertRepository;
    private final BookingStatusTransitionValidator transitionValidator;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary(LocalDate from, LocalDate to, Long concertId) {
        LocalDateTime fromDate = from != null ? from.atStartOfDay() : null;
        LocalDateTime toDate = to != null ? to.atTime(LocalTime.MAX) : null;

        Specification<Booking> specification = buildDashboardSpecification(fromDate, toDate, concertId);
        List<Booking> bookings = bookingRepository.findAll(specification);

        long totalTicketsSold = 0L;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        Map<Long, RevenueByConcertResponse> revenueByConcert = new LinkedHashMap<>();

        for (Booking booking : bookings) {
            for (BookingItem item : booking.getItems()) {
                TicketCategory category = item.getTicketCategory();
                if (category == null || category.getConcert() == null) {
                    continue;
                }

                Long concertIdValue = category.getConcert().getId();
                String concertName = category.getConcert().getName();
                long ticketsSold = item.getQuantity();
                BigDecimal revenue = item.getUnitPrice() != null
                        ? item.getUnitPrice().multiply(BigDecimal.valueOf(ticketsSold))
                        : BigDecimal.ZERO;

                totalTicketsSold += ticketsSold;
                totalRevenue = totalRevenue.add(revenue);

                RevenueByConcertResponse current = revenueByConcert.computeIfAbsent(
                        concertIdValue,
                        id -> new RevenueByConcertResponse(id, concertName, 0L, BigDecimal.ZERO)
                );
                current.setTicketsSold(current.getTicketsSold() + ticketsSold);
                current.setRevenue(current.getRevenue().add(revenue));
            }
        }

        return new DashboardSummaryResponse(totalTicketsSold, totalRevenue, new ArrayList<>(revenueByConcert.values()));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingAdminResponse> listBookings(String status, Long concertId, Long userId, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        Specification<Booking> specification = buildBookingSpecification(status, concertId, userId, fromDate, toDate);
        Page<Booking> bookingPage = bookingRepository.findAll(specification, pageable);
        List<BookingAdminResponse> content = bookingPage.getContent().stream()
                .map(booking -> new BookingAdminResponse(
                        booking.getId(),
                        booking.getUser().getId(),
                        booking.getStatus(),
                        booking.getTotalAmount(),
                        booking.getCreatedAt(),
                        booking.getHoldExpiresAt()
                ))
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageable, bookingPage.getTotalElements());
    }

    Specification<Booking> buildBookingSpecification(String status, Long concertId, Long userId, LocalDate fromDate, LocalDate toDate) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), BookingStatus.valueOf(status.toUpperCase())));
            }
            if (concertId != null) {
                predicates.add(cb.equal(root.join("items").get("ticketCategory").get("concert").get("id"), concertId));
            }
            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate.atStartOfDay()));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate.atTime(LocalTime.MAX)));
            }

            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Booking> buildDashboardSpecification(LocalDateTime fromDate, LocalDateTime toDate, Long concertId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate));
            }
            if (concertId != null) {
                predicates.add(cb.equal(root.join("items").get("ticketCategory").get("concert").get("id"), concertId));
            }
            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    @Transactional
    public PublishedConcertResponse publishConcert(PublishConcertRequest request) {
        Concert concert = new Concert();
        concert.setName(request.getName());
        concert.setEventTime(request.getEventTime());
        concert.setStatus(ConcertStatus.PUBLISHED);

        for (PublishConcertRequest.PublishConcertCategoryRequest categoryRequest : request.getTicketCategories()) {
            TicketCategory category = new TicketCategory();
            category.setName(categoryRequest.getName());
            category.setPrice(categoryRequest.getPrice());
            category.setTotalQuantity(categoryRequest.getTotalQuantity());
            category.setHeldQuantity(0);
            category.setConfirmedQuantity(0);
            concert.addTicketCategory(category);
        }

        Concert savedConcert = concertRepository.save(concert);
        return new PublishedConcertResponse(
                savedConcert.getId(),
                savedConcert.getName(),
                savedConcert.getEventTime(),
                savedConcert.getStatus().name(),
                savedConcert.getTicketCategories().stream()
                        .map(category -> new PublishedTicketCategoryResponse(category.getId(), category.getName(), category.getPrice(), category.getTotalQuantity()))
                        .collect(Collectors.toList())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TicketCategoryAvailabilityResponse getTicketCategoryAvailability(Long ticketCategoryId) {
        TicketCategory category = ticketCategoryRepository.findById(ticketCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket category not found"));
        return new TicketCategoryAvailabilityResponse(
                category.getId(),
                category.getTotalQuantity(),
                category.getHeldQuantity(),
                category.getConfirmedQuantity(),
                category.getAvailableQuantity()
        );
    }

    @Override
    @Transactional
    public Voucher createVoucher(CreateVoucherRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ApiException("INVALID_REQUEST", "endDate must be after startDate", HttpStatus.BAD_REQUEST);
        }
        Voucher voucher = new Voucher();
        voucher.setCode(request.getCode());
        voucher.setDiscountPercent(request.getDiscountPercent());
        voucher.setMaxDiscountAmount(request.getMaxDiscountAmount());
        voucher.setTotalUsageLimit(request.getTotalUsageLimit());
        voucher.setStartDate(request.getStartDate());
        voucher.setEndDate(request.getEndDate());
        return voucherRepository.save(voucher);
    }

    @Override
    @Transactional
    public BookingResponse updateBookingStatus(Long bookingId, UpdateBookingStatusRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        transitionValidator.validateTransition(booking.getStatus(), request.getTargetStatus());

        if (request.getTargetStatus() == BookingStatus.COMPLETED) {
            confirmBooking(booking);
        } else if (request.getTargetStatus() == BookingStatus.EXPIRED || request.getTargetStatus() == BookingStatus.CANCELLED) {
            releaseBooking(booking);
        }

        booking.setStatus(request.getTargetStatus());
        bookingRepository.save(booking);
        return dtoMapper.toBookingResponse(booking);
    }

    private void confirmBooking(Booking booking) {
        for (BookingItem item : booking.getItems()) {
            TicketCategory category = ticketCategoryRepository.findByIdForUpdate(item.getTicketCategory().getId())
                    .orElseThrow(() -> new ApiException("INVALID_REQUEST", "Ticket category not found", HttpStatus.BAD_REQUEST));
            if (category.getAvailableQuantity() < item.getQuantity()) {
                throw new ApiException("SOLD_OUT", "Not enough tickets available", HttpStatus.CONFLICT);
            }
            category.decreaseHeldQuantity(item.getQuantity());
            category.increaseConfirmedQuantity(item.getQuantity());
        }
    }

    private void releaseBooking(Booking booking) {
        for (BookingItem item : booking.getItems()) {
            TicketCategory category = ticketCategoryRepository.findByIdForUpdate(item.getTicketCategory().getId())
                    .orElseThrow(() -> new ApiException("INVALID_REQUEST", "Ticket category not found", HttpStatus.BAD_REQUEST));
            category.decreaseHeldQuantity(item.getQuantity());
        }
        if (booking.getVoucher() != null) {
            Voucher voucher = voucherRepository.findByIdForUpdate(booking.getVoucher().getId())
                    .orElseThrow(() -> new ApiException("VOUCHER_NOT_APPLICABLE", "Voucher not applicable", HttpStatus.BAD_REQUEST));
            voucher.setUsedCount(Math.max(0, voucher.getUsedCount() - 1));
            voucherRepository.save(voucher);
            voucherUsageRepository.findByVoucherIdAndUserId(voucher.getId(), booking.getUser().getId())
                    .ifPresent(voucherUsageRepository::delete);
        }
    }
}
