package com.geekup.concertbooking.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "voucher_usages", uniqueConstraints = {
        @UniqueConstraint(name = "uk_usage_voucher_user", columnNames = {"voucher_id", "user_id"})
})
public class VoucherUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id", nullable = false)
    @Setter(AccessLevel.NONE)
    private Voucher voucher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Setter(AccessLevel.NONE)
    private User user;

    @Column(name = "booking_id", nullable = false)
    @Setter(AccessLevel.NONE)
    private Long bookingId;
}
