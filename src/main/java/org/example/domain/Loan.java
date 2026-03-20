package org.example.domain;

import java.time.LocalDate;

public class Loan {
    private int id;
    private int bookId;
    private int readerId;
    private LocalDate issuedAt;
    private LocalDate returnedAt;

    private String bookTitle;
    private String readerName;

    public Loan() {}

    public Loan(int id, int bookId, int readerId, LocalDate issuedAt, LocalDate returnedAt) {
        this.id         = id;
        this.bookId     = bookId;
        this.readerId   = readerId;
        this.issuedAt   = issuedAt;
        this.returnedAt = returnedAt;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getBookId()                      { return bookId; }
    public void setBookId(int bookId)           { this.bookId = bookId; }

    public int getReaderId()                    { return readerId; }
    public void setReaderId(int readerId)       { this.readerId = readerId; }

    public LocalDate getIssuedAt()              { return issuedAt; }
    public void setIssuedAt(LocalDate d)        { this.issuedAt = d; }

    public LocalDate getReturnedAt()            { return returnedAt; }
    public void setReturnedAt(LocalDate d)      { this.returnedAt = d; }

    public String getBookTitle()                { return bookTitle; }
    public void setBookTitle(String t)          { this.bookTitle = t; }

    public String getReaderName()               { return readerName; }
    public void setReaderName(String n)         { this.readerName = n; }

    public boolean isActive()                   { return returnedAt == null; }

    @Override
    public String toString() {
        String status = isActive() ? "на руках" : ("возвращена " + returnedAt);
        return String.format("[%d] \"%s\" → %s | Выдана: %s | %s",
                id, bookTitle, readerName, issuedAt, status);
    }
}
