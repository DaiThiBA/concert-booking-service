package com.geekup.concertbooking.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vouchers")
public class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Setter
    @Column(nullable = false, length = 50)
    private String code;

    @Setter
    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Setter
    @Column(name = "max_discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal maxDiscountAmount;

    @Setter
    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;

    @Setter
    @Column(name = "total_usage_limit", nullable = false)
    private Integer totalUsageLimit;

    @Setter
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Setter
    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;
}
