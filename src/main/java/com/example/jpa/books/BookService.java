package com.example.jpa.books;

import com.example.jpa.books.dto.CreateBookRequest;
import com.example.jpa.books.dto.BookResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BooksRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BooksRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional
    public BookResponse create(CreateBookRequest request) {
        // находим автора или создаём нового
        Author author = authorRepository.findByName(request.authorName())
                .orElseGet(() -> authorRepository.save(new Author(request.authorName())));

        Book book = new Book(request.title());
        author.addBook(book);          // связываем обе стороны
        bookRepository.save(book);     // persist владельца связи
        return BookResponse.from(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAll() {
        return bookRepository.findAll().stream().map(BookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getByAuthor(Long authorId) {
        Author author = authorRepository.findWithBooks(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Author not found: " + authorId));
        return author.getBooks().stream().map(BookResponse::from).toList();
    }
}