package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Year;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoviesApiTest {
    private static final String BASE = "http://localhost:8080";
    private static final String JSON = "application/json";
    private static MoviesServer server;
    private static HttpClient client;

    @BeforeAll
    static void beforeAll() throws Exception {
        server = new MoviesServer(8080);
        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        server.start();
    }

    @AfterAll
    static void afterAll() {
        server.stop();
    }

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies"))
                .GET()
                .build();

        HttpResponse<String> resp =
                client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(200, resp.statusCode(), "GET /movies должен вернуть 200");

        String contentTypeHeaderValue =
                resp.headers().firstValue("Content-Type").orElse("");
        assertEquals("application/json; charset=UTF-8", contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        String body = resp.body().trim();
        assertTrue(body.startsWith("[") && body.endsWith("]"),
                "Ожидается JSON-массив");
    }

    @Test
    void getAllMovies() throws Exception {
        Gson gson = new Gson();
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies"))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, resp.statusCode());
        assertEquals("[]", resp.body());

        Movie firstMovie = MoviesStore.add("Интерстеллар", 2014);
        Movie secondMovie = MoviesStore.add("Начало", 2011);

        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, resp.statusCode());
        assertEquals(gson.toJson(List.of(firstMovie, secondMovie)), resp.body());
    }

    @Test
    void postMovies_coversAllCases() throws Exception {
        HttpResponse<String> created = post(movieJson("Интерстеллар", 2014), JSON);
        assertEquals(201, created.statusCode(), created.body());
        JsonObject movie = JsonParser.parseString(created.body()).getAsJsonObject();
        assertTrue(movie.has("id"));
        assertEquals("Интерстеллар", movie.get("title").getAsString());
        assertEquals(2014, movie.get("year").getAsInt());

        Object[][] cases = new Object[][] {
                new Object[]{movieJson("", 2000), ErrorResponse.EMPTY_TITLE_DETAIL},
                new Object[]{movieJson("a".repeat(101), 2000), ErrorResponse.LONG_TITLE_DETAIL},
                new Object[]{movieJson("Фильм", 1887), ErrorResponse.invalidYearDetail()},
                new Object[]{movieJson("Фильм", Year.now().getValue() + 2), ErrorResponse.invalidYearDetail()}
        };
        for (Object[] c : cases) {
            assertError(post((String) c[0], JSON), 422, (String) c[1]);
        }
        assertError(post(movieJson("Фильм", 2000), "text/plain"),
                415, ErrorResponse.UNSUPPORTED_MEDIA_TYPE_ERROR);
        assertError(post("{", JSON), 400, ErrorResponse.INVALID_JSON_ERROR);
    }

    private static HttpResponse<String> post(String body, String contentType) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies"))
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static String movieJson(String title, int year) {
        JsonObject json = new JsonObject();
        json.addProperty("title", title);
        json.addProperty("year", year);
        return json.toString();
    }

    private static void assertError(HttpResponse<String> response, int status, String expected) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(JsonParser.parseString(response.body()).getAsJsonObject().has("error"), response.body());
        assertTrue(response.body().contains(expected), response.body());
    }

    @Test
    void getMoviesID() throws Exception {
        Gson gson = new Gson();
        Movie added = MoviesStore.add("Гарри Поттер", 2001);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies/" + added.getId()))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, resp.statusCode());
        assertEquals(gson.toJson(added), resp.body());


        req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies/100"))
                .GET()
                .build();
        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(404, resp.statusCode());
        assertEquals(gson.toJson(ErrorResponse.MOVIE_NOT_FOUND_ERROR), resp.body());

        req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies/one"))
                .GET()
                .build();
        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(400, resp.statusCode());
        assertEquals(gson.toJson(ErrorResponse.INVALID_ID_ERROR), resp.body());
    }

    @Test
    void deleteMovie() throws Exception {
        Gson gson = new Gson();
        Movie added = MoviesStore.add("Интерстеллар", 2014);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies/" + added.getId()))
                .DELETE()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(204, resp.statusCode());
        assertTrue(resp.body().isEmpty(), "Тело должно быть пустым");


        req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies/100"))
                .DELETE()
                .build();
        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(404, resp.statusCode());
        assertEquals(gson.toJson(ErrorResponse.MOVIE_NOT_FOUND_ERROR), resp.body());

        req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies/one"))
                .DELETE()
                .build();
        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(400, resp.statusCode());
        assertEquals(gson.toJson(ErrorResponse.INVALID_ID_ERROR), resp.body());
    }

    @Test
    void filtrationForYear() throws Exception {
        Gson gson = new Gson();
        Movie added = MoviesStore.add("Начало", 2010);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies?year=" + added.getYear()))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(200, resp.statusCode());
        assertEquals("[" + gson.toJson(added) + "]", resp.body());

        req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies?year=0"))
                .GET()
                .build();

        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(404, resp.statusCode());
        assertEquals(gson.toJson(ErrorResponse.MOVIE_NOT_FOUND_ERROR), resp.body());

        req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies?year=one"))
                .GET()
                .build();

        resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(400, resp.statusCode());
        assertEquals(gson.toJson(ErrorResponse.INVALID_YEAR_PARAM_ERROR), resp.body());
    }
}
