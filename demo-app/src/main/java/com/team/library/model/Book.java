package com.team.library.model;

import java.util.ArrayList;
import java.util.List;

public class Book {
    private Long id;
    private String title;
    private String author;
    private String genre;
    private String vibeTag; // e.g., "Rainy Sunday", "Late-Night Coding"
    private int totalCopies;
    private int availableCopies;
    private List<String> borrowedBy = new ArrayList<>();
    private List<String> readerNotes = new ArrayList<>();

    public Book() {}

    public Book(Long id, String title, String author, String genre, String vibeTag, int totalCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.vibeTag = vibeTag;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getVibeTag() { return vibeTag; }
    public void setVibeTag(String vibeTag) { this.vibeTag = vibeTag; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public List<String> getBorrowedBy() { return borrowedBy; }
    public void setBorrowedBy(List<String> borrowedBy) { this.borrowedBy = borrowedBy; }

    public List<String> getReaderNotes() { return readerNotes; }
    public void setReaderNotes(List<String> readerNotes) { this.readerNotes = readerNotes; }
}