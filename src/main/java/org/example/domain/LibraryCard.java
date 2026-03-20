package org.example.domain;

import java.time.LocalDate;

public class LibraryCard {
    private int id;
    private LocalDate startDate;
    private LocalDate expirationDate;
    private int categoryId;

    private String categoryName;

    public LibraryCard() {}

    public LibraryCard(int id, LocalDate startDate, LocalDate expirationDate, int categoryId) {
        this.id             = id;
        this.startDate      = startDate;
        this.expirationDate = expirationDate;
        this.categoryId     = categoryId;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public LocalDate getStartDate()             { return startDate; }
    public void setStartDate(LocalDate d)       { this.startDate = d; }

    public LocalDate getExpirationDate()        { return expirationDate; }
    public void setExpirationDate(LocalDate d)  { this.expirationDate = d; }

    public int getCategoryId()                  { return categoryId; }
    public void setCategoryId(int categoryId)   { this.categoryId = categoryId; }

    public String getCategoryName()             { return categoryName; }
    public void setCategoryName(String n)       { this.categoryName = n; }

    @Override
    public String toString() {
        return String.format("[%d] Действует: %s → %s | Категория: %s",
                id, startDate, expirationDate,
                categoryName != null ? categoryName : String.valueOf(categoryId));
    }
}
