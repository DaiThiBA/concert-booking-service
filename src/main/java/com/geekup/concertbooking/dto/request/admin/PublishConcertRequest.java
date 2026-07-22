package com.geekup.concertbooking.dto.request.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PublishConcertRequest {

    @NotBlank
    private String name;

    @NotNull
    private LocalDateTime eventTime;

    @NotEmpty
    @Valid
    private List<PublishConcertCategoryRequest> ticketCategories;

    @Getter
    @Setter
    public static class PublishConcertCategoryRequest {

        @NotBlank
        private String name;

        @NotNull
        private java.math.BigDecimal price;

        @NotNull
        private Integer totalQuantity;
    }
}
