package com.bookmymovies.service;

import com.bookmymovies.dto.MovieDto;
import com.bookmymovies.entity.Movie;
import com.bookmymovies.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieDto addMovie(MovieDto movieDto) {
        Movie movie = Movie.builder()
                .title(movieDto.getTitle())
                .language(movieDto.getLanguage())
                .genre(movieDto.getGenre())
                .duration(movieDto.getDuration())
                .rating(movieDto.getRating())
                .releaseDate(movieDto.getReleaseDate())
                .build();
        Movie savedMovie = movieRepository.save(movie);
        return mapToDto(savedMovie);
    }

    public List<MovieDto> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<MovieDto> searchMovies(String query) {
        // Simple search logic: check title, else language, else genre
        // ideally could adhere to specific strategy or criteria
        List<Movie> movies = movieRepository.findByTitleContainingIgnoreCase(query);
        if (movies.isEmpty()) {
            movies = movieRepository.findByLanguageIgnoreCase(query);
        }
        if (movies.isEmpty()) {
            movies = movieRepository.findByGenreIgnoreCase(query);
        }
        return movies.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public MovieDto getMovieById(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movieId));
        return mapToDto(movie);
    }

    private MovieDto mapToDto(Movie movie) {
        return MovieDto.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .language(movie.getLanguage())
                .genre(movie.getGenre())
                .duration(movie.getDuration())
                .rating(movie.getRating())
                .releaseDate(movie.getReleaseDate())
                .build();
    }
}
