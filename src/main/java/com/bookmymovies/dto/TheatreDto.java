package com.bookmymovies.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TheatreDto {
    private Long theatreId;
    private String name;
    private String location;
    private int numberOfScreens;
    private List<ScreenDto> screens;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScreenDto {
        private Long screenId;
        private String screenName;
    }
}
