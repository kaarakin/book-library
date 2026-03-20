package org.example.service;

import org.example.domain.Book;

import java.util.List;

public interface BookService {
    Book add(String title, String author, String genre, int year, String isbn);
    void remove(int id);
    List<Book> getAll();
    List<Book> getByName(String name);
}
