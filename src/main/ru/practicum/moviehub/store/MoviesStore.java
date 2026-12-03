package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class MoviesStore {
    private int id = 0;
    private static List<Movie> allMoviesList = new LinkedList<>();

    public static List<Movie> getAllMoviesList() {
        return allMoviesList;
    }

    public Movie add(String title, int year) {
        id++;
        Movie movie = new Movie(title, year, id);
        allMoviesList.add(movie);
        return movie;
    }

    public static Optional<Movie> get(String title, int year) {
        Optional<Movie> foundMovie = allMoviesList.stream()
                .filter(movie -> movie.getTitle().equalsIgnoreCase(title) && movie.getYear() == year)
                .findFirst();
        if (foundMovie.isEmpty()) {
            return null;
        } else {
            return foundMovie;
        }
    }
}