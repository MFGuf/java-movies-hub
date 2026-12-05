package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpServer;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.net.InetSocketAddress;

public class MoviesServer {
    HttpServer server;

    public MoviesServer(int port) throws IOException {
        try {
            MoviesStore ms = new MoviesStore();
            server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/movies", new MoviesHandler(ms));
        } catch (IOException ex) {
            System.out.println("Произошла ошибка при создании сервера, стек-трейс: " + ex.getStackTrace());
        }
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }
}