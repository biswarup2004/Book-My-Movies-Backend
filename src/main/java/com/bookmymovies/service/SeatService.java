package com.bookmymovies.service;

import com.bookmymovies.dto.SeatDto;
import com.bookmymovies.entity.Screen;
import com.bookmymovies.entity.Seat;
import com.bookmymovies.repository.ScreenRepository;
import com.bookmymovies.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;

    public SeatDto addSeat(SeatDto seatDto) {
        Screen screen = screenRepository.findById(seatDto.getScreenId())
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        Seat seat = Seat.builder()
                .seatNumber(seatDto.getSeatNumber())
                .seatRow(seatDto.getSeatRow())
                .seatType(seatDto.getSeatType())
                .screen(screen)
                .build();

        Seat savedSeat = seatRepository.save(seat);
        return mapToDto(savedSeat);
    }

    public List<SeatDto> getSeatsByScreen(Long screenId) {
        return seatRepository.findByScreenScreenId(screenId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private SeatDto mapToDto(Seat seat) {
        return SeatDto.builder()
                .seatId(seat.getSeatId())
                .seatNumber(seat.getSeatNumber())
                .seatRow(seat.getSeatRow())
                .seatType(seat.getSeatType())
                .screenId(seat.getScreen().getScreenId())
                .build();
    }
}
