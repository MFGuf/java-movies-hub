package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.ArrayList;
import java.util.List;

public class MoviesStore {
    private static List<Movie> allMoviesList = new ArrayList<>();

    public static List<Movie> getAllMoviesList() {
        return allMoviesList;
    }
}