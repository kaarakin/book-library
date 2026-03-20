package org.example.repository.impl;

import org.example.config.DbConnection;
import org.example.domain.LibraryCardCategory;
import org.example.repository.LibraryCardCategoryRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresLibraryCardCategoryRepository implements LibraryCardCategoryRepository {

    private static final String INSERT =
            "INSERT INTO library_card_categories (name, book_limit) VALUES (?, ?) RETURNING id";

    private static final String DELETE =
            "DELETE FROM library_card_categories WHERE id = ?";

    private static final String SELECT_ALL =
            "SELECT id, name, book_limit FROM library_card_categories ORDER BY name";

    private static final String SELECT_BY_ID =
            "SELECT id, name, book_limit FROM library_card_categories WHERE id = ?";

    @Override
    public void add(LibraryCardCategory category) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, category.getName());
            ps.setInt(2,    category.getBookLimit());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) category.setId(rs.getInt("id"));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления категории: " + e.getMessage(), e);
        }
    }

    @Override
    public void remove(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления категории: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LibraryCardCategory> findAll() {
        List<LibraryCardCategory> list = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения категорий: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public LibraryCardCategory findById(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска категории: " + e.getMessage(), e);
        }
        return null;
    }

    private static LibraryCardCategory map(ResultSet rs) throws SQLException {
        return new LibraryCardCategory(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("book_limit")
        );
    }
}

