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

    public Book borrowBook(Long id, String readerName) {
        if (readerName == null || readerName.isBlank()) {
            throw new IllegalArgumentException("Tell us who is borrowing the book (readerName is required).");
        }
        Book book = getBookById(id);
        String cleanReader = readerName.trim();

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Sorry! All copies of '" + book.getTitle() + "' are currently checked out.");
        }
        if (book.getBorrowedBy().contains(cleanReader)) {
            throw new IllegalStateException(cleanReader + " already has a copy of '" + book.getTitle() + "' checked out.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.getBorrowedBy().add(cleanReader);
        return repository.save(book);
    }

    public Book returnBook(Long id, String readerName, String reviewNote) {
        if (readerName == null || readerName.isBlank()) {
            throw new IllegalArgumentException("Please provide the readerName returning this book.");
        }
        Book book = getBookById(id);
        String cleanReader = readerName.trim();

        if (!book.getBorrowedBy().remove(cleanReader)) {
            throw new IllegalStateException(cleanReader + " does not have '" + book.getTitle() + "' checked out.");
        }

        book.setAvailableCopies(book.getAvailableCopies() + 1);
        if (reviewNote != null && !reviewNote.isBlank()) {
            book.getReaderNotes().add(cleanReader + ": \"" + reviewNote.trim() + "\"");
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