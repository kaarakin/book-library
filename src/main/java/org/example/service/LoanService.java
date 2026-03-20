package org.example.service;

import org.example.domain.Loan;

import java.util.List;

public interface LoanService {
    Loan issue(int bookId, int readerId);
    void returnBook(int bookId);
    List<Loan> getAll();
    List<Loan> getActiveByReader(int readerId);
    List<Object[]> getPopularBooks(int limit);
}
