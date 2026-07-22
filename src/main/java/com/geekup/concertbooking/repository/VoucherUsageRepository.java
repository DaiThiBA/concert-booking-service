package com.geekup.concertbooking.repository;

import com.geekup.concertbooking.entity.VoucherUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoucherUsageRepository extends JpaRepository<VoucherUsage, Long> {

    Optional<VoucherUsage> findByVoucherIdAndUserId(Long voucherId, Long userId);
}
