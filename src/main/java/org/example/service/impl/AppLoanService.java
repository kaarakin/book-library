package org.example.service.impl;

import org.example.domain.*;
import org.example.repository.*;
import org.example.service.LoanService;

import java.util.List;

public class AppLoanService implements LoanService {

    private final LoanRepository loanRepo;
    private final BookRepository bookRepo;
    private final ReaderRepository readerRepo;
    private final LibraryCardRepository cardRepo;
    private final LibraryCardCategoryRepository categoryRepo;

    public AppLoanService(LoanRepository loanRepo,
                           BookRepository bookRepo,
                           ReaderRepository readerRepo,
                           LibraryCardRepository cardRepo,
                           LibraryCardCategoryRepository categoryRepo) {
        this.loanRepo     = loanRepo;
        this.bookRepo     = bookRepo;
        this.readerRepo   = readerRepo;
        this.cardRepo     = cardRepo;
        this.categoryRepo = categoryRepo;
    }

    @Override
    public Loan issue(int bookId, int readerId) {
        Book book = bookRepo.findById(bookId);
        if (book == null)
            throw new IllegalArgumentException("Книга с id=" + bookId + " не найдена.");

        Reader reader = readerRepo.findById(readerId);
        if (reader == null)
            throw new IllegalArgumentException("Читатель с id=" + readerId + " не найден.");

        // Проверяем лимит по категории билета
        LibraryCard card = cardRepo.findById(reader.getLibraryCardId());
        if (card != null) {
            LibraryCardCategory cat = categoryRepo.findById(card.getCategoryId());
            if (cat != null) {
                int activeCount = loanRepo.getActiveByReader(readerId).size();
                if (activeCount >= cat.getBookLimit()) {
                    throw new IllegalStateException(
                            String.format("Читатель достиг лимита книг (%d) по категории \"%s\".",
                                    cat.getBookLimit(), cat.getName()));
                }
            }
        }

        if (loanRepo.isBookIssued(bookId))
            throw new IllegalStateException(
                    "Книга \"" + book.getTitle() + "\" уже выдана другому читателю.");

        Loan loan = new Loan();
        loan.setBookId(bookId);
        loan.setReaderId(readerId);
        loanRepo.issue(loan);
        return loan;
    }

    @Override
    public void returnBook(int bookId) {
        Book book = bookRepo.findById(bookId);
        if (book == null)
            throw new IllegalArgumentException("Книга с id=" + bookId + " не найдена.");
        if (!loanRepo.isBookIssued(bookId))
            throw new IllegalStateException(
                    "Книга \"" + book.getTitle() + "\" не числится как выданная.");
        loanRepo.returnBook(bookId);
    }

    @Override
    public List<Loan> getAll() {
        return loanRepo.getAll();
    }

    @Override
    public List<Loan> getActiveByReader(int readerId) {
        Reader reader = readerRepo.findById(readerId);
        if (reader == null)
            throw new IllegalArgumentException("Читатель с id=" + readerId + " не найден.");
        return loanRepo.getActiveByReader(readerId);
    }

    @Override
    public List<Object[]> getPopularBooks(int limit) {
        if (limit <= 0) limit = 10;
        return loanRepo.getPopularBooks(limit);
    }
}