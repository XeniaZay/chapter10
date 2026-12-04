package com.example.jpa.books;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id") // FK в таблице orders
    private Author author;

    public void setAuthor(Author author){
        this.author = author;
    }
    public Long getId(){
        return id;
    }
    public String getTitle(){
        return title;
    }
    public Author getAuthor(){
        return author;
    }

    public void setTitle(String title){
        this.title = title;
    }

}

