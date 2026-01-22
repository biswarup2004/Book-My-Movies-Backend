package com.bookmymovies.repository;

import com.bookmymovies.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByScreenScreenId(Long screenId);

    List<Seat> findByScreen(com.bookmymovies.entity.Screen screen);
}
