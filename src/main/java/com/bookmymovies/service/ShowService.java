package com.bookmymovies.service;

import com.bookmymovies.dto.ShowDto;
import com.bookmymovies.dto.ShowSeatDto;
import com.bookmymovies.entity.*;
import com.bookmymovies.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowService {

        private final ShowRepository showRepository;
        private final MovieRepository movieRepository;
        private final TheatreRepository theatreRepository;
        private final ScreenRepository screenRepository;
        private final SeatRepository seatRepository;
        private final BookingRepository bookingRepository;

        public ShowDto addShow(ShowDto showDto) {
                Movie movie = movieRepository.findById(showDto.getMovieId())
                                .orElseThrow(() -> new RuntimeException("Movie not found"));
                Theatre theatre = theatreRepository.findById(showDto.getTheatreId())
                                .orElseThrow(() -> new RuntimeException("Theatre not found"));
                Screen screen = screenRepository.findById(showDto.getScreenId())
                                .orElseThrow(() -> new RuntimeException("Screen not found"));

                // Validate screen belongs to theatre
                if (!screen.getTheatre().getTheatreId().equals(theatre.getTheatreId())) {
                        throw new RuntimeException("Screen does not belong to the selected theatre");
                }

                Show show = Show.builder()
                                .movie(movie)
                                .theatre(theatre)
                                .screen(screen)
                                .showTime(showDto.getShowTime())
                                .pricePerSeat(showDto.getPricePerSeat())
                                .build();

                Show savedShow = showRepository.save(show);
                return mapToDto(savedShow);
        }

        public List<ShowDto> getShowsByMovie(Long movieId) {
                return showRepository.findByMovieMovieId(movieId).stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        public List<ShowDto> getShowsByTheatre(Long theatreId) {
                return showRepository.findByTheatreTheatreId(theatreId).stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        public ShowDto getShowById(Long showId) {
                Show show = showRepository.findById(showId)
                                .orElseThrow(() -> new RuntimeException("Show not found"));
                return mapToDto(show);
        }

        public List<ShowSeatDto> getShowSeats(Long showId) {
                Show show = showRepository.findById(showId)
                                .orElseThrow(() -> new RuntimeException("Show not found"));

                List<Seat> allSeats = seatRepository.findByScreenScreenId(show.getScreen().getScreenId());

                // Find active bookings (not CANCELLED)
                List<Booking> bookings = bookingRepository.findByShowShowIdAndStatusNot(showId,
                                BookingStatus.CANCELLED);

                // Collect booked seat IDs
                Set<Long> bookedSeatIds = bookings.stream()
                                .flatMap(booking -> booking.getSeats().stream())
                                .map(Seat::getSeatId)
                                .collect(Collectors.toSet());

                return allSeats.stream()
                                .map(seat -> mapToShowSeatDto(seat, bookedSeatIds.contains(seat.getSeatId()),
                                                show.getPricePerSeat()))
                                .collect(Collectors.toList());
        }

        private ShowSeatDto mapToShowSeatDto(Seat seat, boolean isBooked, double price) {
                return ShowSeatDto.builder()
                                .seatId(seat.getSeatId())
                                .seatNumber(seat.getSeatNumber())
                                .seatRow(seat.getSeatRow())
                                .seatType(seat.getSeatType())
                                .price(price) // Could add logic for PREMIUM price
                                .isBooked(isBooked)
                                .build();
        }

        private ShowDto mapToDto(Show show) {
                return ShowDto.builder()
                                .showId(show.getShowId())
                                .movieId(show.getMovie().getMovieId())
                                .movieTitle(show.getMovie().getTitle())
                                .theatreId(show.getTheatre().getTheatreId())
                                .theatreName(show.getTheatre().getName())
                                .screenId(show.getScreen().getScreenId())
                                .screenName(show.getScreen().getScreenName())
                                .showTime(show.getShowTime())
                                .pricePerSeat(show.getPricePerSeat())
                                .build();
        }
}
