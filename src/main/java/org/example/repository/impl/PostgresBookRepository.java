package org.example.repository.impl;


import org.example.config.DbConnection;
import org.example.domain.Book;
import org.example.repository.BookRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostgresBookRepository implements BookRepository {

    private static final String INSERT =
            "INSERT INTO books (title, author, genre, year, isbn) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING id";

    private static final String DELETE =
            "DELETE FROM books WHERE id = ?";

    // pg_trgm индекс idx_books_title_trgm обрабатывает произвольный ILIKE
    private static final String SELECT_BY_NAME =
            "SELECT id, title, author, genre, year, isbn FROM books " +
                    "WHERE title ILIKE ? ORDER BY title";

    private static final String SELECT_ALL =
            "SELECT id, title, author, genre, year, isbn FROM books ORDER BY title";

    private static final String SELECT_BY_ID =
            "SELECT id, title, author, genre, year, isbn FROM books WHERE id = ?";

    @Override
    public void add(Book book) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getGenre());
            ps.setInt(4,    book.getYear());
            ps.setString(5, book.getIsbn());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) book.setId(rs.getInt("id"));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления книги: " + e.getMessage(), e);
        }
    }

    @Override
    public void remove(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления книги: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Book> getAll() {
        List<Book> books = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) books.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения списка книг: " + e.getMessage(), e);
        }
        return books;
    }

    @Override
    public List<Book> getByName(String name) {
        List<Book> books = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_NAME)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) books.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска книги: " + e.getMessage(), e);
        }
        return books;
    }

    @Override
    public Book findById(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска книги: " + e.getMessage(), e);
        }
        return null;
    }

    private static Book map(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("genre"),
                rs.getInt("year"),
                rs.getString("isbn")
        );
    }
}

