package com.geekup.concertbooking.service.impl;

import com.geekup.concertbooking.dto.response.ConcertDetailResponse;
import com.geekup.concertbooking.dto.response.ConcertSummaryResponse;
import com.geekup.concertbooking.dto.response.TicketCategoryResponse;
import com.geekup.concertbooking.entity.Concert;
import com.geekup.concertbooking.exception.ResourceNotFoundException;
import com.geekup.concertbooking.mapper.DtoMapper;
import com.geekup.concertbooking.repository.ConcertRepository;
import com.geekup.concertbooking.service.ConcertService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConcertServiceImpl implements ConcertService {

    private final ConcertRepository concertRepository;
    private final DtoMapper dtoMapper;

    @Override
    @Cacheable(cacheNames = "concerts")
    public Page<ConcertSummaryResponse> listConcerts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Concert> concertPage = concertRepository.findAll(pageable);
        List<ConcertSummaryResponse> content = concertPage.stream()
                .map(dtoMapper::toConcertSummaryResponse)
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageable, concertPage.getTotalElements());
    }

    @Override
    @Cacheable(cacheNames = "concertDetails", key = "#id")
    public ConcertDetailResponse getConcertDetail(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Concert not found"));
        return dtoMapper.toConcertDetailResponse(concert);
    }

    @Override
    @Cacheable(cacheNames = "concertTicketCategories", key = "#id")
    public List<TicketCategoryResponse> getTicketCategoriesByConcertId(Long id) {
        Concert concert = concertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Concert not found"));
        return concert.getTicketCategories().stream()
                .map(dtoMapper::toTicketCategoryResponse)
                .collect(Collectors.toList());
    }

}
