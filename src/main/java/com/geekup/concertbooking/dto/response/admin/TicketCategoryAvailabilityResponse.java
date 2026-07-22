package com.geekup.concertbooking.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TicketCategoryAvailabilityResponse {

    private Long ticketCategoryId;
    private int totalQuantity;
    private int heldQuantity;
    private int confirmedQuantity;
    private int availableQuantity;
}
