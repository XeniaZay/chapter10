package com.example.jpa.books;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class BookService {
    private final BooksRepository repo;

    public BookService(BooksRepository repo){
        this.repo = repo;
    }

    @Transactional
    public Page<BookDto> findByAuthor(String name, Pageable pageable) {
        return repo.findByAuthorName(name, pageable)
                .map(b -> new BookDto(b.getId(), b.getTitle(), b.getAuthor().getName()));
    }

}
