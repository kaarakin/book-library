package org.example.repository.impl;

import org.example.config.DbConnection;
import org.example.domain.LibraryCard;
import org.example.repository.LibraryCardRepository;

import java.sql.*;

public class PostgresLibraryCardRepository implements LibraryCardRepository {

    private static final String INSERT =
            "INSERT INTO library_cards (start_date, expiration_date, category_id) " +
                    "VALUES (?, ?, ?) RETURNING id";

    private static final String DELETE =
            "DELETE FROM library_cards WHERE id = ?";

    private static final String SELECT_BY_ID =
            "SELECT lc.id, lc.start_date, lc.expiration_date, lc.category_id, " +
                    "       lcc.name AS category_name " +
                    "FROM library_cards lc " +
                    "JOIN library_card_categories lcc ON lcc.id = lc.category_id " +
                    "WHERE lc.id = ?";

    @Override
    public void add(LibraryCard card) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setDate(1, Date.valueOf(card.getStartDate()));
            ps.setDate(2, Date.valueOf(card.getExpirationDate()));
            ps.setInt(3,  card.getCategoryId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) card.setId(rs.getInt("id"));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка создания билета: " + e.getMessage(), e);
        }
    }

    @Override
    public void remove(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления билета: " + e.getMessage(), e);
        }
    }

    @Override
    public LibraryCard findById(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LibraryCard card = new LibraryCard(
                            rs.getInt("id"),
                            rs.getDate("start_date").toLocalDate(),
                            rs.getDate("expiration_date").toLocalDate(),
                            rs.getInt("category_id")
                    );
                    card.setCategoryName(rs.getString("category_name"));
                    return card;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска билета: " + e.getMessage(), e);
        }
        return null;
    }
}

