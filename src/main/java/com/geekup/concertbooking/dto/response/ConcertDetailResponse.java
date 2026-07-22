package com.geekup.concertbooking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConcertDetailResponse {

    private Long id;
    private String name;
    private LocalDateTime eventTime;
    private String status;
    private List<TicketCategoryResponse> ticketCategories;
}
