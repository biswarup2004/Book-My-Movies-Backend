package com.bookmymovies.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowDto {
    private Long showId;
    private Long movieId;
    private String movieTitle;
    private Long theatreId;
    private String theatreName;
    private Long screenId;
    private String screenName;
    private LocalDateTime showTime;
    private double pricePerSeat;
}
