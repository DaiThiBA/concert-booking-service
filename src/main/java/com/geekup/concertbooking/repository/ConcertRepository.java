package com.geekup.concertbooking.repository;

import com.geekup.concertbooking.entity.Concert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConcertRepository extends JpaRepository<Concert, Long> {

    Page<Concert> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"ticketCategories"})
    Optional<Concert> findById(Long id);
}
