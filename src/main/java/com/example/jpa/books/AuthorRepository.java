package com.example.jpa.books;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByName(String name);

    // JOIN FETCH: подгружаем книги вместе с автором одним запросом
    @Query("select a from Author a left join fetch a.books where a.id = :id")
    Optional<Author> findWithBooks(@Param("id") Long id);
}