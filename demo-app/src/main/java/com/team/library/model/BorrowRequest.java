package com.team.library.model;

public class BorrowRequest {
    private String readerName;
    private String reviewNote; // Optional note left when returning a book

    public BorrowRequest() {}

    public String getReaderName() { return readerName; }
    public void setReaderName(String readerName) { this.readerName = readerName; }

    public String getReviewNote() { return reviewNote; }
    public void setReviewNote(String reviewNote) { this.reviewNote = reviewNote; }
}