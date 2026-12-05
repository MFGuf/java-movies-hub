package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

public class MoviesStore {
    private static int id = 0;
    private static final List<Movie> allMoviesList = new LinkedList<>();

    public static List<Movie> getAllMoviesList() {
        return allMoviesList;
    }

    public static Movie add(String title, int year) {
        id++;
        Movie movie = new Movie(title, year, id);
        allMoviesList.add(movie);
        return movie;
    }

    public static Optional<Movie> get(int id) {
        Optional<Movie> foundMovie = allMoviesList.stream()
                .filter(movie -> movie.getId() == id)
                .findFirst();
        if (foundMovie.isEmpty()) {
            return Optional.empty();
        } else {
            return foundMovie;
        }
    }

    public static boolean delete(int id) {
        Optional<Movie> foundMovie = allMoviesList.stream()
                .filter(movie -> movie.getId() == id)
                .findFirst();
        if (foundMovie.isEmpty()) {
            return false;
        } else {
            allMoviesList.remove(foundMovie.get());
            return true;
        }
    }

    public static List<Movie> filter(int year) {
        return allMoviesList.stream()
                .filter(movie -> movie.getYear() == year)
                .toList();
    }
}