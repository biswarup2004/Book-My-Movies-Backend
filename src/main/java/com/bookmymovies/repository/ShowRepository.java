package com.bookmymovies.repository;

import com.bookmymovies.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieMovieId(Long movieId);

    List<Show> findByTheatreTheatreId(Long theatreId);
}
