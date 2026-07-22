package com.geekup.concertbooking.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ticket_categories")
public class TicketCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "concert_id", nullable = false)
    @Setter(AccessLevel.PACKAGE)
    private Concert concert;

    @Setter
    @Column(nullable = false, length = 100)
    private String name;

    @Setter
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Setter
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity;

    @Setter
    @Column(name = "held_quantity", nullable = false)
    private Integer heldQuantity = 0;

    @Setter
    @Column(name = "confirmed_quantity", nullable = false)
    private Integer confirmedQuantity = 0;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public int getAvailableQuantity() {
        return totalQuantity - heldQuantity - confirmedQuantity;
    }

    public void increaseHeldQuantity(int additionalQuantity) {
        this.heldQuantity += additionalQuantity;
    }

    public void decreaseHeldQuantity(int releasedQuantity) {
        this.heldQuantity -= releasedQuantity;
    }

    public void increaseConfirmedQuantity(int confirmedQuantity) {
        this.confirmedQuantity += confirmedQuantity;
    }
}
