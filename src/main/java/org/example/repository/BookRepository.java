package org.example.repository;

import org.example.domain.Book;

import java.util.List;

public interface BookRepository {
    void add(Book book);
    void remove(int id);
    List<Book> getAll();
    List<Book> getByName(String name);
    Book findById(int id);
}
