package com.bookmymovies.config;

import com.bookmymovies.entity.*;
import com.bookmymovies.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Data Seeding...");

        if (userRepository.count() == 0) {
            seedUserData();
        } else {
            System.out.println("Users already exist. Skipping User seeding.");
        }

        if (movieRepository.count() == 0) {
            seedMovieData();
        } else {
            System.out.println("Movies already exist. Skipping Movie seeding.");
        }

        if (theatreRepository.count() == 0) {
            seedTheatreData(); // This handles Screens and Seats (via cascade for Screens, manual for Seats)
        } else {
            System.out.println("Theatres already exist. Skipping Theatre/Screen/Seat seeding.");
        }

        // Double check screens and seats if theatres existed but maybe screens didn't
        // (unlikely with current logic but good for safety)
        if (screenRepository.count() == 0 && theatreRepository.count() > 0) {
            // Logic to add screens to existing theatres if needed, but for now assuming
            // theatre creation handles it
        }

        if (showRepository.count() == 0) {
            seedShowData();
        } else {
            System.out.println("Shows already exist. Skipping Show seeding.");
        }

        if (bookingRepository.count() == 0) {
            seedBookingData();
        } else {
            System.out.println("Bookings already exist. Skipping Booking seeding.");
        }

        System.out.println("Data seeding process finished.");
    }

    private void seedUserData() {
        List<User> users = new ArrayList<>();

        // Admin user
        users.add(User.builder()
                .name("Admin User")
                .email("admin@bookmymovies.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build());

        // Regular users
        for (int i = 1; i <= 9; i++) {
            users.add(User.builder()
                    .name("User " + i)
                    .email("user" + i + "@example.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(Role.USER)
                    .build());
        }
        userRepository.saveAll(users);
        System.out.println("Seeded 10 Users");
    }

    private void seedMovieData() {
        List<Movie> movies = new ArrayList<>();
        String[] genres = { "Action", "Drama", "Comedy", "Sci-Fi", "Horror" };
        String[] languages = { "English", "Hindi", "Tamil", "Telugu", "Spanish" };

        for (int i = 1; i <= 10; i++) {
            movies.add(Movie.builder()
                    .title("Movie Title " + i)
                    .language(languages[i % languages.length])
                    .genre(genres[i % genres.length])
                    .duration(100 + (i * 5))
                    .rating(3.0 + (i % 3))
                    .releaseDate(LocalDate.now().minusDays(i * 10))
                    .build());
        }
        movieRepository.saveAll(movies);
        System.out.println("Seeded 10 Movies");
    }

    private void seedTheatreData() {
        List<Theatre> theatres = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Theatre theatre = Theatre.builder()
                    .name("Theatre " + i)
                    .location("Location " + i)
                    .numberOfScreens(1) // Simplifying to 1 screen per theatre for this task to ensure 10 screens
                    .build();

            // Create Screen for this theatre
            Screen screen = Screen.builder()
                    .screenName("Screen 1")
                    .theatre(theatre)
                    .build();

            theatre.setScreens(new ArrayList<>(List.of(screen))); // Managing the relationship

            // We need to save theatre first if we weren't using CascadeType.ALL, but since
            // we are:
            // Actually, let's update relations carefully.
            // Screen needs theatre set.

            theatres.add(theatre);
        }
        // Save theatres (cascades to screens)
        List<Theatre> savedTheatres = theatreRepository.saveAll(theatres);

        // Now seed seats for the screens
        for (Theatre theatre : savedTheatres) {
            for (Screen screen : theatre.getScreens()) {
                seedSeatsForScreen(screen);
            }
        }
        System.out.println("Seeded 10 Theatres and Screens");
    }

    private void seedSeatsForScreen(Screen screen) {
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            seats.add(Seat.builder()
                    .seatNumber("A" + i)
                    .seatRow("A")
                    .seatType(i <= 5 ? "PREMIUM" : "CLASSIC")
                    .screen(screen)
                    .build());
        }
        seatRepository.saveAll(seats);
        // System.out.println("Seeded 10 Seats for Screen " + screen.getScreenId());
    }

    private void seedShowData() {
        List<Movie> movies = movieRepository.findAll();
        List<Screen> screens = screenRepository.findAll();
        List<Show> shows = new ArrayList<>();
        Random random = new Random();

        for (int i = 1; i <= 10; i++) {
            Screen randomScreen = screens.get(i - 1); // One show per screen ideally
            Movie randomMovie = movies.get(random.nextInt(movies.size()));

            shows.add(Show.builder()
                    .movie(randomMovie)
                    .theatre(randomScreen.getTheatre())
                    .screen(randomScreen)
                    .showTime(LocalDateTime.now().plusDays(i).withHour(10 + (i % 5)).withMinute(0))
                    .pricePerSeat(150.0 + (i * 10))
                    .build());
        }
        showRepository.saveAll(shows);
        System.out.println("Seeded 10 Shows");
    }

    private void seedBookingData() {
        List<User> users = userRepository.findAll();
        List<Show> shows = showRepository.findAll();
        List<Booking> bookings = new ArrayList<>();
        Random random = new Random();

        for (int i = 1; i <= 10; i++) {
            User randomUser = users.get(random.nextInt(users.size()));
            Show randomShow = shows.get(i - 1); // One booking per show

            // Find seats for this show's screen
            // Since we don't have a direct method here, let's fetch seats via repository
            List<Seat> seats = seatRepository.findByScreen(randomShow.getScreen());
            // Pick first 2 seats
            List<Seat> bookingSeats = seats.subList(0, 2);

            bookings.add(Booking.builder()
                    .user(randomUser)
                    .show(randomShow)
                    .seats(bookingSeats)
                    .totalPrice(randomShow.getPricePerSeat() * bookingSeats.size())
                    .status(BookingStatus.CONFIRMED)
                    .bookingDate(LocalDateTime.now())
                    .build());
        }
        bookingRepository.saveAll(bookings);
        System.out.println("Seeded 10 Bookings");
    }
}
