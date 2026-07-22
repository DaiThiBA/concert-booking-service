package com.geekup.concertbooking.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class PublishedConcertResponse {

    private Long id;
    private String name;
    private LocalDateTime eventTime;
    private String status;
    private List<PublishedTicketCategoryResponse> ticketCategories;
}
