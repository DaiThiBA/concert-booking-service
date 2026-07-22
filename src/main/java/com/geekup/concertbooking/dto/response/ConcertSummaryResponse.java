package com.geekup.concertbooking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConcertSummaryResponse {

    private Long id;
    private String name;
    private LocalDateTime eventTime;
    private String status;
}
