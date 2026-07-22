package com.geekup.concertbooking.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class RevenueByConcertResponse {

    private Long concertId;
    private String concertName;
    private long ticketsSold;
    private BigDecimal revenue;
}
