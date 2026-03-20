package org.example.repository.impl;

import org.example.config.DbConnection;
import org.example.domain.Book;
import org.example.domain.Loan;
import org.example.repository.LoanRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresLoanRepository implements LoanRepository {

    private static final String INSERT =
            "INSERT INTO loans (book_id, reader_id, issued_at) " +
                    "VALUES (?, ?, CURRENT_DATE) RETURNING id, issued_at";

    // Использует partial индекс idx_loans_active (WHERE returned_at IS NULL)
    private static final String RETURN_BOOK =
            "UPDATE loans SET returned_at = CURRENT_DATE " +
                    "WHERE book_id = ? AND returned_at IS NULL";

    private static final String SELECT_ALL =
            "SELECT l.id, l.book_id, l.reader_id, l.issued_at, l.returned_at, " +
                    "       b.title AS book_title, r.full_name AS reader_name " +
                    "FROM loans l " +
                    "JOIN books   b ON b.id = l.book_id " +
                    "JOIN readers r ON r.id = l.reader_id " +
                    "ORDER BY l.issued_at DESC";

    // Использует индекс idx_loans_reader
    private static final String SELECT_ACTIVE_BY_READER =
            "SELECT l.id, l.book_id, l.reader_id, l.issued_at, l.returned_at, " +
                    "       b.title AS book_title, r.full_name AS reader_name " +
                    "FROM loans l " +
                    "JOIN books   b ON b.id = l.book_id " +
                    "JOIN readers r ON r.id = l.reader_id " +
                    "WHERE l.reader_id = ? AND l.returned_at IS NULL " +
                    "ORDER BY l.issued_at DESC";

    private static final String IS_ISSUED =
            "SELECT 1 FROM loans WHERE book_id = ? AND returned_at IS NULL LIMIT 1";

    private static final String POPULAR_BOOKS =
            "SELECT b.id, b.title, b.author, b.genre, b.year, b.isbn, " +
                    "       COUNT(l.id) AS loan_count " +
                    "FROM books b " +
                    "LEFT JOIN loans l ON l.book_id = b.id " +
                    "GROUP BY b.id " +
                    "ORDER BY loan_count DESC " +
                    "LIMIT ?";

    @Override
    public void issue(Loan loan) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getReaderId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                loan.setId(rs.getInt("id"));
                loan.setIssuedAt(rs.getDate("issued_at").toLocalDate());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка выдачи книги: " + e.getMessage(), e);
        }
    }

    @Override
    public void returnBook(int bookId) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(RETURN_BOOK)) {
            ps.setInt(1, bookId);
            int updated = ps.executeUpdate();
            if (updated == 0)
                throw new RuntimeException("Активная выдача для книги id=" + bookId + " не найдена.");
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка возврата книги: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Loan> getAll() {
        List<Loan> loans = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) loans.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения выдач: " + e.getMessage(), e);
        }
        return loans;
    }

    @Override
    public List<Loan> getActiveByReader(int readerId) {
        List<Loan> loans = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACTIVE_BY_READER)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) loans.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска выдач читателя: " + e.getMessage(), e);
        }
        return loans;
    }

    @Override
    public boolean isBookIssued(int bookId) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(IS_ISSUED)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка проверки статуса книги: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Object[]> getPopularBooks(int limit) {
        List<Object[]> result = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(POPULAR_BOOKS)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("genre"),
                            rs.getInt("year"),
                            rs.getString("isbn")
                    );
                    result.add(new Object[]{book, rs.getLong("loan_count")});
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения популярных книг: " + e.getMessage(), e);
        }
        return result;
    }

    private static Loan map(ResultSet rs) throws SQLException {
        Loan loan = new Loan(
                rs.getInt("id"),
                rs.getInt("book_id"),
                rs.getInt("reader_id"),
                rs.getDate("issued_at").toLocalDate(),
                rs.getDate("returned_at") != null ? rs.getDate("returned_at").toLocalDate() : null
        );
        loan.setBookTitle(rs.getString("book_title"));
        loan.setReaderName(rs.getString("reader_name"));
        return loan;
    }
}

