package org.example.dao;

import org.example.entity.Tournament;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TournamentDao {

    // CREATE
    public Tournament save(Connection conn, Tournament tournament) throws SQLException {
        String sql = "INSERT INTO Tournament (name, start_date) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tournament.getName());
            // Конвертация LocalDate -> java.sql.Date
            ps.setDate(2, Date.valueOf(tournament.getStartDate()));
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                tournament.setId(rs.getInt(1));
            }
            return tournament;
        }
    }

    // READ by id
    public Tournament findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, name, start_date FROM Tournament WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Tournament tournament = new Tournament();
                tournament.setId(rs.getInt("id"));
                tournament.setName(rs.getString("name"));
                // Конвертация java.sql.Date -> LocalDate
                Date sqlDate = rs.getDate("start_date");
                if (sqlDate != null) {
                    tournament.setStartDate(sqlDate.toLocalDate());
                }
                return tournament;
            }
            return null;
        }
    }

    // READ all, отсортированные по дате (по возрастанию)
    public List<Tournament> findAllSortedByDate(Connection conn) throws SQLException {
        String sql = "SELECT id, name, start_date FROM Tournament ORDER BY start_date";
        List<Tournament> tournaments = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Tournament tournament = new Tournament();
                tournament.setId(rs.getInt("id"));
                tournament.setName(rs.getString("name"));
                Date sqlDate = rs.getDate("start_date");
                if (sqlDate != null) {
                    tournament.setStartDate(sqlDate.toLocalDate());
                }
                tournaments.add(tournament);
            }
        }
        return tournaments;
    }

    // READ all (без сортировки)
    public List<Tournament> findAll(Connection conn) throws SQLException {
        return findAllSortedByDate(conn); // можно просто вызвать сортированный, но для полноты оставим
    }

    // UPDATE
    public void update(Connection conn, Tournament tournament) throws SQLException {
        String sql = "UPDATE Tournament SET name = ?, start_date = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tournament.getName());
            ps.setDate(2, Date.valueOf(tournament.getStartDate()));
            ps.setInt(3, tournament.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Tournament WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Пагинация для Tournament (с сортировкой по дате)
    public List<Tournament> findAll(Connection conn, int limit, int offset) throws SQLException {
        String sql = "SELECT id, name, start_date FROM Tournament ORDER BY start_date LIMIT ? OFFSET ?";
        List<Tournament> tournaments = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Tournament tournament = new Tournament();
                tournament.setId(rs.getInt("id"));
                tournament.setName(rs.getString("name"));
                Date sqlDate = rs.getDate("start_date");
                if (sqlDate != null) {
                    tournament.setStartDate(sqlDate.toLocalDate());
                }
                tournaments.add(tournament);
            }
        }
        return tournaments;
    }
}