package org.example.service.impl;

import org.example.domain.Book;
import org.example.repository.BookRepository;
import org.example.service.BookService;

import java.util.List;

public class AppBookService implements BookService {

    private final BookRepository bookRepository;

    public AppBookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Book add(String title, String author, String genre, int year, String isbn) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Название книги не может быть пустым.");
        if (author == null || author.isBlank())
            throw new IllegalArgumentException("Имя автора не может быть пустым.");

        Book book = new Book();
        book.setTitle(title.trim());
        book.setAuthor(author.trim());
        book.setGenre(genre == null ? "" : genre.trim());
        book.setYear(year);
        book.setIsbn(isbn == null ? "" : isbn.trim());

        bookRepository.add(book);
        return book;
    }

    @Override
    public void remove(int id) {
        bookRepository.remove(id);
    }

    @Override
    public List<Book> getAll() {
        return bookRepository.getAll();
    }

    @Override
    public List<Book> getByName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Введите поисковый запрос.");
        return bookRepository.getByName(name.trim());
    }
}