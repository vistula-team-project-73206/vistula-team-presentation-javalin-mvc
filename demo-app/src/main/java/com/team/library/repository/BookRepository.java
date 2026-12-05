package com.team.library.repository;

import com.team.library.model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class BookRepository {
    private final Map<Long, Book> shelf = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public BookRepository() {
        // Pre-seed our Cozy Corner shelf with 4 starter books
        save(new Book(null, "Clean Code", "Robert C. Martin", "Software Engineering", "Late-Night Coding", 3));
        save(new Book(null, "The Midnight Library", "Matt Haig", "Fiction", "Rainy Sunday", 2));
        save(new Book(null, "Designing Data-Intensive Applications", "Martin Kleppmann", "Systems", "Deep Focus", 1));
        save(new Book(null, "Dune", "Frank Herbert", "Sci-Fi", "Epic Escape", 2));
    }

    public List<Book> findAll() {
        return new ArrayList<>(shelf.values());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(shelf.get(id));
    }

    public List<Book> searchByKeyword(String keyword) {
        String lower = keyword.toLowerCase();
        return shelf.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower)
                        || b.getAuthor().toLowerCase().contains(lower)
                        || b.getGenre().toLowerCase().contains(lower)
                        || (b.getVibeTag() != null && b.getVibeTag().toLowerCase().contains(lower)))
                .toList();
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idSequence.getAndIncrement());
        }
        shelf.put(book.getId(), book);
        return book;
    }

    public boolean deleteById(Long id) {
        return shelf.remove(id) != null;
    }
}