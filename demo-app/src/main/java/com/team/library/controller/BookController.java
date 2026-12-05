package com.team.library.controller;

import com.team.library.model.Book;
import com.team.library.model.BorrowRequest;
import com.team.library.service.LibraryService;
import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;

public class BookController {
    private final LibraryService service;

    public BookController(LibraryService service) {
        this.service = service;
    }

    public void registerRoutes(RoutesConfig routes) {
        routes.get("/api/books", this::getAllBooks);
        routes.get("/api/books/stats", this::getStats);
        routes.get("/api/books/{id}", this::getBookById);
        routes.post("/api/books", this::donateBook);
        routes.post("/api/books/{id}/borrow", this::borrowBook);
        routes.post("/api/books/{id}/return", this::returnBook);
        routes.delete("/api/books/{id}", this::deleteBook);
    }

    private void getAllBooks(Context ctx) {
        String query = ctx.queryParam("q");
        boolean onlyAvailable = "true".equalsIgnoreCase(ctx.queryParam("available"));
        ctx.status(200).json(service.browseBooks(query, onlyAvailable));
    }

    private void getBookById(Context ctx) {
        ctx.status(200).json(service.getBookById(parseId(ctx)));
    }

    private void donateBook(Context ctx) {
        Book incoming = ctx.bodyAsClass(Book.class);
        Book saved = service.addBook(incoming);
        ctx.status(201).json(saved);
    }

    private void borrowBook(Context ctx) {
        Long id = parseId(ctx);
        BorrowRequest req = ctx.bodyAsClass(BorrowRequest.class);
        ctx.status(200).json(service.borrowBook(id, req.getReaderName()));
    }

    private void returnBook(Context ctx) {
        Long id = parseId(ctx);
        BorrowRequest req = ctx.bodyAsClass(BorrowRequest.class);
        ctx.status(200).json(service.returnBook(id, req.getReaderName(), req.getReviewNote()));
    }

    private void deleteBook(Context ctx) {
        service.removeBook(parseId(ctx));
        ctx.status(204);
    }

    private void getStats(Context ctx) {
        ctx.status(200).json(service.getShelfSummary());
    }

    private Long parseId(Context ctx) {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Book ID must be a valid number.");
        }
    }
}