package org.example.domain;

public class Book {
    private int id;
    private String title;
    private String author;
    private String genre;
    private int year;
    private String isbn;

    public Book() {}

    public Book(int id, String title, String author, String genre, int year, String isbn) {
        this.id     = id;
        this.title  = title;
        this.author = author;
        this.genre  = genre;
        this.year   = year;
        this.isbn   = isbn;
    }

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }

    public String getTitle()             { return title; }
    public void setTitle(String title)   { this.title = title; }

    public String getAuthor()            { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre()             { return genre; }
    public void setGenre(String genre)   { this.genre = genre; }

    public int getYear()                 { return year; }
    public void setYear(int year)        { this.year = year; }

    public String getIsbn()              { return isbn; }
    public void setIsbn(String isbn)     { this.isbn = isbn; }

    @Override
    public String toString() {
        return String.format("[%d] \"%s\" — %s (%d) | Жанр: %s | ISBN: %s",
                id, title, author, year, genre, isbn);
    }
}
