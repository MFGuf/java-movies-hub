package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;

public class MoviesHandler extends BaseHttpHandler { // Расширьте базовый класс BaseHttpHandler

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            if (MoviesStore.getAllMoviesList().isEmpty()) {
                sendJson(ex, 200, "[]");
            } else {
                sendJson(ex, 200, MoviesStore.getAllMoviesList().toString());
            }
        }
    }
}
