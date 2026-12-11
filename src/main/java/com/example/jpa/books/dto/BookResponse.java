package com.example.jpa.books.dto;

public record BookResponse(Long id, String title, String authorName) {

    public static BookResponse from(com.example.jpa.books.Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor().getName());
    }
}