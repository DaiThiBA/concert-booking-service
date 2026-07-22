package com.geekup.concertbooking.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReserveBookingItem {

    @NotNull
    private Long ticketCategoryId;

    @NotNull
    @Positive
    private Integer quantity;
}
