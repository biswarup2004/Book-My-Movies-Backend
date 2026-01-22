package com.bookmymovies.service;

import com.bookmymovies.dto.TheatreDto;
import com.bookmymovies.entity.Screen;
import com.bookmymovies.entity.Theatre;
import com.bookmymovies.repository.ScreenRepository;
import com.bookmymovies.repository.TheatreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;

    public TheatreDto addTheatre(TheatreDto theatreDto) {
        Theatre theatre = Theatre.builder()
                .name(theatreDto.getName())
                .location(theatreDto.getLocation())
                .numberOfScreens(theatreDto.getNumberOfScreens())
                .build();

        // If screens are provided, add them (logic simplified)

        Theatre savedTheatre = theatreRepository.save(theatre);

        // Initialize screens if needed based on count or provided list
        // For now, let's assume screens are added separately or user adds them later
        // OR we can auto-generate screens based on numberOfScreens
        if (theatreDto.getNumberOfScreens() > 0) {
            for (int i = 1; i <= theatreDto.getNumberOfScreens(); i++) {
                Screen screen = Screen.builder()
                        .screenName("Screen " + i)
                        .theatre(savedTheatre)
                        .build();
                screenRepository.save(screen);
            }
        }

        return mapToDto(savedTheatre);
    }

    public List<TheatreDto> getAllTheatres() {
        return theatreRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private TheatreDto mapToDto(Theatre theatre) {
        List<Screen> screens = screenRepository.findByTheatreTheatreId(theatre.getTheatreId());
        List<TheatreDto.ScreenDto> screenDtos = screens.stream()
                .map(s -> TheatreDto.ScreenDto.builder()
                        .screenId(s.getScreenId())
                        .screenName(s.getScreenName())
                        .build())
                .collect(Collectors.toList());

        return TheatreDto.builder()
                .theatreId(theatre.getTheatreId())
                .name(theatre.getName())
                .location(theatre.getLocation())
                .numberOfScreens(theatre.getNumberOfScreens())
                .screens(screenDtos)
                .build();
    }
}
