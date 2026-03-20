package org.example.domain;

public class LibraryCardCategory {
    private int id;
    private String name;
    private int bookLimit;

    public LibraryCardCategory() {}

    public LibraryCardCategory(int id, String name, int bookLimit) {
        this.id        = id;
        this.name      = name;
        this.bookLimit = bookLimit;
    }

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }

    public int getBookLimit()             { return bookLimit; }
    public void setBookLimit(int limit)   { this.bookLimit = limit; }

    @Override
    public String toString() {
        return String.format("[%d] %s (лимит книг: %d)", id, name, bookLimit);
    }
}
