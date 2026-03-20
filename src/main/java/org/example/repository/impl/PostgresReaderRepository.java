package org.example.repository.impl;

import org.example.config.DbConnection;
import org.example.domain.Reader;
import org.example.repository.ReaderRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresReaderRepository implements ReaderRepository {
    private static final String INSERT =
            "INSERT INTO readers (library_card_id, full_name, email, phone_number, registration_date) " +
                    "VALUES (?, ?, ?, ?, CURRENT_DATE) RETURNING id, registration_date";

    private static final String DELETE =
            "DELETE FROM readers WHERE id = ?";

    private static final String SELECT_ALL =
            "SELECT id, library_card_id, full_name, email, phone_number, registration_date " +
                    "FROM readers ORDER BY full_name";

    private static final String SELECT_BY_NAME =
            "SELECT id, library_card_id, full_name, email, phone_number, registration_date " +
                    "FROM readers WHERE full_name ILIKE ? LIMIT 1";

    private static final String SELECT_BY_ID =
            "SELECT id, library_card_id, full_name, email, phone_number, registration_date " +
                    "FROM readers WHERE id = ?";

    @Override
    public void add(Reader reader) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setInt(1,    reader.getLibraryCardId());
            ps.setString(2, reader.getFullName());
            ps.setString(3, reader.getEmail());
            ps.setString(4, reader.getPhoneNumber());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                reader.setId(rs.getInt("id"));
                reader.setRegistrationDate(rs.getDate("registration_date").toLocalDate());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка регистрации читателя: " + e.getMessage(), e);
        }
    }

    @Override
    public void remove(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления читателя: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Reader> getAll() {
        List<Reader> list = new ArrayList<>();
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения читателей: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Reader getByName(String name) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_NAME)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска читателя: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Reader findById(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска читателя: " + e.getMessage(), e);
        }
        return null;
    }

    private static Reader map(ResultSet rs) throws SQLException {
        return new Reader(
                rs.getInt("id"),
                rs.getInt("library_card_id"),
                rs.getString("full_name"),
                rs.getDate("registration_date").toLocalDate(),
                rs.getString("email"),
                rs.getString("phone_number")
        );
    }
}
