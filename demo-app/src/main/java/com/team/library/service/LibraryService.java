package com.team.library.service;

import com.team.library.model.Book;
import com.team.library.repository.BookRepository;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class LibraryService {
    private final BookRepository repository;

    public LibraryService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> browseBooks(String query, boolean onlyAvailable) {
        List<Book> books = (query != null && !query.isBlank())
                ? repository.searchByKeyword(query.trim())
                : repository.findAll();

        if (onlyAvailable) {
            return books.stream()
                    .filter(b -> b.getAvailableCopies() > 0)
                    .toList();
        }
        return books;
    }

    public Book getBookById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book #" + id + " does not exist on our shelf."));
    }

    public Book addBook(Book newBook) {
        if (newBook == null || newBook.getTitle() == null || newBook.getTitle().isBlank()) {
            throw new IllegalArgumentException("Every book needs a title!");
        }
        if (newBook.getAuthor() == null || newBook.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Author name cannot be empty.");
        }
        if (newBook.getTotalCopies() < 1) {
            throw new IllegalArgumentException("You must donate at least 1 copy.");
        }
        if (newBook.getGenre() == null || newBook.getGenre().isBlank()) {
            newBook.setGenre("General");
        }
        if (newBook.getVibeTag() == null || newBook.getVibeTag().isBlank()) {
            newBook.setVibeTag("Cozy Read");
        }
        newBook.setId(null);
        newBook.setAvailableCopies(newBook.getTotalCopies());
        return repository.save(newBook);
    }

    private String normalizeAndValidateReaderName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            throw new IllegalArgumentException("Reader name must not be blank.");
        }
        String trimmed = rawName.trim();
        // Allow letters (including Unicode/accents), spaces, hyphens, and apostrophes — reject digits/symbols
        if (!trimmed.matches("^[\\p{L}][\\p{L} '\\-]*$")) {
            throw new IllegalArgumentException("Reader name must contain only letters, spaces, hyphens, or apostrophes (no numbers).");
        }
        return trimmed;
    }

    public Book borrowBook(Long id, String readerName) {
        String cleanName = normalizeAndValidateReaderName(readerName);
        Book book = getBookById(id);

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Sorry! All copies of '" + book.getTitle() + "' are currently checked out.");
        }
        boolean alreadyBorrowed = book.getBorrowedBy().stream()
                .anyMatch(existing -> existing.equalsIgnoreCase(cleanName));
        if (alreadyBorrowed) {
            throw new IllegalStateException(cleanName + " already has a copy of '" + book.getTitle() + "' checked out.");
        }

        book.getBorrowedBy().add(cleanName);
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return repository.save(book);
    }

    public Book returnBook(Long id, String readerName, String reviewNote) {
        String cleanName = normalizeAndValidateReaderName(readerName);
        Book book = getBookById(id);

        String matchedBorrower = book.getBorrowedBy().stream()
                .filter(existing -> existing.equalsIgnoreCase(cleanName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active loan found for reader: " + cleanName));

        book.getBorrowedBy().remove(matchedBorrower);
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        if (reviewNote != null && !reviewNote.isBlank()) {
            book.getReaderNotes().add(cleanName + ": \"" + reviewNote.trim() + "\"");
        }
        return repository.save(book);
    }

    public void removeBook(Long id) {
        Book book = getBookById(id);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new IllegalStateException("Cannot remove '" + book.getTitle() + "' while copies are still borrowed!");
        }
        repository.deleteById(id);
    }

    public Map<String, Object> getShelfSummary() {
        List<Book> all = repository.findAll();
        int totalTitles = all.size();
        int totalCopies = all.stream().mapToInt(Book::getTotalCopies).sum();
        int availableCopies = all.stream().mapToInt(Book::getAvailableCopies).sum();

        return Map.of(
                "libraryName", "The Cozy Corner Community Library",
                "totalTitles", totalTitles,
                "totalPhysicalCopies", totalCopies,
                "availableOnShelf", availableCopies,
                "currentlyCheckedOut", totalCopies - availableCopies
        );
    }
}