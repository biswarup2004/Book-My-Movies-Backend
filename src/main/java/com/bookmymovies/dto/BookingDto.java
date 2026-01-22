package com.bookmymovies.dto;

import com.bookmymovies.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class BookingDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingRequest {
        private Long showId;
        private List<Long> seatIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingResponse {
        private Long bookingId;
        private Long showId;
        private String movieTitle;
        private String theatreName;
        private String screenName;
        private List<String> seatNumbers;
        private double totalPrice;
        private BookingStatus status;
        private LocalDateTime bookingDate;
    }
}
