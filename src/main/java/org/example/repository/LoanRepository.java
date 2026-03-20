package org.example.repository;

import org.example.domain.Loan;

import java.util.List;

public interface LoanRepository {
    void issue(Loan loan);
    void returnBook(int bookId);
    List<Loan> getAll();
    List<Loan> getActiveByReader(int readerId);
    boolean isBookIssued(int bookId);
    List<Object[]> getPopularBooks(int limit);
}
