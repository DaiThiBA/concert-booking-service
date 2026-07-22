package com.geekup.concertbooking.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class DashboardSummaryResponse {

    private long totalTicketsSold;
    private BigDecimal totalRevenue;
    private List<RevenueByConcertResponse> revenueByConcert;
}
