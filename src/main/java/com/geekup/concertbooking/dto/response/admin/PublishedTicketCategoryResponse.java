package com.geekup.concertbooking.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class PublishedTicketCategoryResponse {

    private Long id;
    private String name;
    private BigDecimal price;
    private Integer totalQuantity;
}
