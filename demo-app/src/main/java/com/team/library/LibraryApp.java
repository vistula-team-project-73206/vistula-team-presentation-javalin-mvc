package com.team.library;

import com.team.library.controller.BookController;
import com.team.library.repository.BookRepository;
import com.team.library.service.LibraryService;
import io.javalin.Javalin;
import java.util.Map;
import java.util.NoSuchElementException;

public class LibraryApp {
    public static void main(String[] args) {
        // Explicit Layered Architecture Wiring (Repository -> Service -> Controller)
        BookRepository repository = new BookRepository();
        LibraryService service = new LibraryService(repository);
        BookController controller = new BookController(service);

        Javalin app = Javalin.create(config -> {
            // Serve the HTML/CSS/JS View layer from src/main/resources/public
            config.staticFiles.add("/public");

            controller.registerRoutes(config.routes);

            // Clean HTTP Status Code Mapping
            config.routes.exception(IllegalArgumentException.class, (e, ctx) ->
                    ctx.status(400).json(Map.of("status", 400, "error", e.getMessage()))
            );
            config.routes.exception(NoSuchElementException.class, (e, ctx) ->
                    ctx.status(404).json(Map.of("status", 404, "error", e.getMessage()))
            );
            config.routes.exception(IllegalStateException.class, (e, ctx) ->
                    ctx.status(409).json(Map.of("status", 409, "error", e.getMessage()))
            );
        });

        app.start(7070);
        System.out.println("Cozy Corner Library UI: http://localhost:7070/");
        System.out.println("Cozy Corner REST API:   http://localhost:7070/api/books");
    }
}