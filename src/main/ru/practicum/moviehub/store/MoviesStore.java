package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.LinkedList;
import java.util.List;

public class MoviesStore {
    private int id = 0;
    private static List<Movie> allMoviesList = new LinkedList<>();

    public static List<Movie> getAllMoviesList() {
        return allMoviesList;
    }

    public void add(Movie movie) {
        allMoviesList.add(movie);
        id++;
    }

    public int getId() {
        return id;
    }
}