package com.example.jpa.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookRepositoryTest {
    @Autowired
    TestEntityManager em;
    @Autowired BooksRepository repo;

    @Test
    void findsByAuthorName() {
        Author a = new Author(); a.setName("Tolkien");
        Book b = new Book(); b.setTitle("LOTR");
        a.addBook(b);
        em.persistAndFlush(a);

        Page<Book> page = repo.findByAuthorName("Tolkien", PageRequest.of(0, 10));
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("LOTR");
    }
}
