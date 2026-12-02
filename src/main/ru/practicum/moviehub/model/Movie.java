package ru.practicum.moviehub.model;

public class Movie {
    private static String title; // название
    private static int year;
    private static int id;// год выпуска

    public Movie(String title, int year) {
        this.title = title;
        this.year = year;
    }

    public static int getYear() {
        return year;
    }

    public static String getTitle() {
        return title;
    }
}