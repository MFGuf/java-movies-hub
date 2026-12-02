package ru.practicum.moviehub.model;

import ru.practicum.moviehub.store.MoviesStore;

public class Movie {
    private String title; // название
    private int year; // год выпуска
    private int id;
    private static MoviesStore moviesStore = new MoviesStore();

    public Movie(String title, int year) {
        this.title = title;
        this.year = year;
        moviesStore.add(new Movie(title, year));
        this.id = moviesStore.getId();
    }

    public int getYear() {
        return year;
    }

    public String getTitle() {
        return title;
    }
}