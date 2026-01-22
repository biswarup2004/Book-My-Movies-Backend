package com.bookmymovies.repository;

import com.bookmymovies.entity.Booking;
import com.bookmymovies.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserEmail(String email);

    List<Booking> findByShowShowId(Long showId);

    List<Booking> findByShowShowIdAndStatusNot(Long showId, BookingStatus status);

    // Custom query to find conflicting bookings
    @Query("SELECT b FROM Booking b JOIN b.seats s WHERE b.show.showId = :showId AND s.seatId IN :seatIds AND b.status = 'CONFIRMED'")
    List<Booking> findConflictingBookings(@Param("showId") Long showId, @Param("seatIds") List<Long> seatIds);
}
