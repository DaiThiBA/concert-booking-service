package com.geekup.concertbooking.repository;

import com.geekup.concertbooking.entity.TicketCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select tc from TicketCategory tc where tc.id = :id")
    Optional<TicketCategory> findByIdForUpdate(Long id);
}
