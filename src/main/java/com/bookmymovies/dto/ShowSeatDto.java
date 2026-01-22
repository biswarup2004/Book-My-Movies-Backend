package com.bookmymovies.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeatDto {
    private Long seatId;
    private String seatNumber;
    private String seatRow;
    private String seatType;
    private double price;
    private boolean isBooked;
}
