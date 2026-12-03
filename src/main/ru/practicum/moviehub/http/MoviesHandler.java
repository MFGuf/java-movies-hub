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

public class MoviesHandler extends BaseHttpHandler { // Расширьте базовый класс BaseHttpHandler
    private final Gson gson = new Gson();
    MoviesStore ms = new MoviesStore();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            if (MoviesStore.getAllMoviesList().isEmpty()) {
                sendJson(ex, 200, "[]");
            } else {
                sendJson(ex, 200, gson.toJson(MoviesStore.getAllMoviesList()));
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
        }
    }
}
