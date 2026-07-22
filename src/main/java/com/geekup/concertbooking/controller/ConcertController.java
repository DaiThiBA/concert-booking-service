package com.geekup.concertbooking.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.geekup.concertbooking.dto.response.ConcertDetailResponse;
import com.geekup.concertbooking.dto.response.ConcertSummaryResponse;
import com.geekup.concertbooking.dto.response.TicketCategoryResponse;
import com.geekup.concertbooking.service.ConcertService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Concerts", description = "Public concert and ticket category endpoints")
@Validated
@RestController
@RequestMapping("/api/v1/concerts")
@RequiredArgsConstructor
public class ConcertController {

    private final ConcertService concertService;

    @GetMapping
    public ResponseEntity<Page<ConcertSummaryResponse>> listConcerts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return ResponseEntity.ok(concertService.listConcerts(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConcertDetailResponse> getConcert(@PathVariable Long id) {
        return ResponseEntity.ok(concertService.getConcertDetail(id));
    }

    @GetMapping("/{id}/ticket-categories")
    public ResponseEntity<List<TicketCategoryResponse>> getTicketCategories(@PathVariable Long id) {
        return ResponseEntity.ok(concertService.getTicketCategoriesByConcertId(id));
    }
}
