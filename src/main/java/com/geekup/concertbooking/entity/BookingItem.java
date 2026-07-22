package com.geekup.concertbooking.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "booking_items")
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @Setter(AccessLevel.PACKAGE)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_category_id", nullable = false)
    @Setter
    private TicketCategory ticketCategory;

    @Column(nullable = false)
    @Setter
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    @Setter
    private BigDecimal unitPrice;
}
