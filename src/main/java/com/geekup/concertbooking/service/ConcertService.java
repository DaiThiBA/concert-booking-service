package com.geekup.concertbooking.service;

import com.geekup.concertbooking.dto.response.ConcertDetailResponse;
import com.geekup.concertbooking.dto.response.ConcertSummaryResponse;
import com.geekup.concertbooking.dto.response.TicketCategoryResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ConcertService {

    Page<ConcertSummaryResponse> listConcerts(int page, int size);

    ConcertDetailResponse getConcertDetail(Long id);

    List<TicketCategoryResponse> getTicketCategoriesByConcertId(Long id);
}
