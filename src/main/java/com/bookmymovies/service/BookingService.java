package com.bookmymovies.service;

import com.bookmymovies.dto.BookingDto;
import com.bookmymovies.entity.*;
import com.bookmymovies.repository.BookingRepository;
import com.bookmymovies.repository.SeatRepository;
import com.bookmymovies.repository.ShowRepository;
import com.bookmymovies.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    @Transactional
    public BookingDto.BookingResponse createBooking(BookingDto.BookingRequest request) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new RuntimeException("Show not found"));

        List<Seat> seats = seatRepository.findAllById(request.getSeatIds());
        if (seats.size() != request.getSeatIds().size()) {
            throw new RuntimeException("One or more seats not found");
        }

        // Validate seats belong to the show's screen
        for (Seat seat : seats) {
            if (!seat.getScreen().getScreenId().equals(show.getScreen().getScreenId())) {
                throw new RuntimeException(
                        "Seat " + seat.getSeatNumber() + " does not belong to the screen showing this movie");
            }
        }

        // Check for double booking
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(show.getShowId(),
                request.getSeatIds());
        if (!conflictingBookings.isEmpty()) {
            throw new RuntimeException("One or more selected seats are already booked");
        }

        double totalPrice = show.getPricePerSeat() * seats.size();

        Booking booking = Booking.builder()
                .user(user)
                .show(show)
                .seats(seats)
                .totalPrice(totalPrice)
                .status(BookingStatus.CONFIRMED)
                .bookingDate(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    public List<BookingDto.BookingResponse> getUserBookings() {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return bookingRepository.findByUserEmail(userEmail).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BookingDto.BookingResponse mapToResponse(Booking booking) {
        List<String> seatNumbers = booking.getSeats().stream()
                .map(Seat::getSeatNumber)
                .collect(Collectors.toList());

        return BookingDto.BookingResponse.builder()
                .bookingId(booking.getBookingId())
                .showId(booking.getShow().getShowId())
                .movieTitle(booking.getShow().getMovie().getTitle())
                .theatreName(booking.getShow().getTheatre().getName())
                .screenName(booking.getShow().getScreen().getScreenName())
                .seatNumbers(seatNumbers)
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .bookingDate(booking.getBookingDate())
                .build();
    }
}
