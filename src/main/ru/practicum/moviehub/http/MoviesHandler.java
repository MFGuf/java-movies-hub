package ru.practicum.moviehub.http;

import com.google.gson.*;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MoviesHandler extends BaseHttpHandler {
    private final Gson gson = new Gson();
    MoviesStore ms;

    public MoviesHandler(MoviesStore ms) {
        this.ms = ms;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            String[] url = ex.getRequestURI().getPath().split("/");
            String query = ex.getRequestURI().getQuery();
            if (url.length == 2 && url[1].equals("movies") && query == null) {
                if (ms.getAllMoviesList().isEmpty()) {
                    sendJson(ex, 200, "[]");
                } else {
                    sendJson(ex, 200, gson.toJson(ms.getAllMoviesList()));
                }
            } else if (url.length == 3 && url[1].equals("movies")) {
                try {
                    int id = Integer.parseInt(url[2]);
                    Optional<Movie> foundMovie = ms.get(id);

                    if (foundMovie.isEmpty()) {
                        sendJson(ex, 404, gson.toJson(ErrorResponse.MOVIE_NOT_FOUND_ERROR));
                    } else {
                        sendJson(ex, 200, gson.toJson(foundMovie.get()));
                    }
                } catch (NumberFormatException e) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.INVALID_ID_ERROR));
                }
            } else if (url.length == 2 && query != null) {
                try {
                    int year = Integer.parseInt(query.substring("year=".length()));

                    List<Movie> foundMovies = ms.filter(year);
                    if (foundMovies.isEmpty()) {
                        sendJson(ex, 404, gson.toJson(ErrorResponse.MOVIE_NOT_FOUND_ERROR));
                    } else {
                        sendJson(ex, 200, gson.toJson(foundMovies));
                    }
                } catch (NumberFormatException e) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.INVALID_YEAR_PARAM_ERROR));
                }
            }
        } else if (method.equalsIgnoreCase("POST")) {
            String contentType = ex.getRequestHeaders().getFirst("Content-Type");
            if (contentType == null || !contentType.toLowerCase().contains("application/json")) {
                sendJson(ex, 415, gson.toJson(ErrorResponse.unsupportedMediaType()));
                return;
            }

            JsonObject jsonObject;
            try (InputStreamReader reader = new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                if (element == null || !element.isJsonObject()) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.invalidJson()));
                    return;
                }
                jsonObject = element.getAsJsonObject();
            } catch (JsonSyntaxException | JsonIOException e) {
                sendJson(ex, 400, gson.toJson(ErrorResponse.invalidJson()));
                return;
            }

            String title = null;
            if (jsonObject.has("title") && !jsonObject.get("title").isJsonNull()) {
                if (!jsonObject.get("title").isJsonPrimitive() || !jsonObject.get("title").getAsJsonPrimitive().isString()) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.invalidJson()));
                    return;
                }
                title = jsonObject.get("title").getAsString();
            }

            int year = 0;
            if (jsonObject.has("year") && !jsonObject.get("year").isJsonNull()) {
                if (!jsonObject.get("year").isJsonPrimitive() || !jsonObject.get("year").getAsJsonPrimitive().isNumber()) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.invalidJson()));
                    return;
                }
                try {
                    year = jsonObject.get("year").getAsInt();
                } catch (Exception e) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.invalidJson()));
                    return;
                }
            }

            List<String> details = new ArrayList<>();
            if (title == null || title.isBlank()) {
                details.add(ErrorResponse.EMPTY_TITLE_DETAIL);
            } else if (title.length() > 100) {
                details.add(ErrorResponse.LONG_TITLE_DETAIL);
            }

            int maxYear = Year.now().getValue() + 1;
            if (year < 1888 || year > maxYear) {
                details.add(ErrorResponse.invalidYearDetail());
            }

            if (!details.isEmpty()) {
                sendJson(ex, 422, gson.toJson(ErrorResponse.validation(details)));
                return;
            }

            Movie createdMovie = ms.add(title, year);
            sendJson(ex, 201, gson.toJson(createdMovie));
        } else if (method.equalsIgnoreCase("DELETE")) {
            String[] url = ex.getRequestURI().getPath().split("/");
            if (url.length == 3 && url[1].equals("movies")) {
                try {
                    int id = Integer.parseInt(url[2]);

                    if (ms.delete(id)) {
                        sendNoContent(ex);
                    } else {
                        sendJson(ex, 404, gson.toJson(ErrorResponse.MOVIE_NOT_FOUND_ERROR));
                    }
                } catch (NumberFormatException e) {
                    sendJson(ex, 400, gson.toJson(ErrorResponse.INVALID_ID_ERROR));
                }
            }
        } else {
            sendJson(ex, 405, gson.toJson(ErrorResponse.METHOD_NOT_ALLOWED_ERROR));
        }
    }
}
