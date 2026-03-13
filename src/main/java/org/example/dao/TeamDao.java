package org.example.dao;

import org.example.entity.Team;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDao {

    // Вставка новой команды
    public Team save(Connection conn, Team team) throws SQLException {
        String sql = "INSERT INTO Team (name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, team.getName());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                team.setId(rs.getInt(1));
            }
            return team;
        }
    }

    // Поиск по ID
    public Team findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, name FROM Team WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Team(rs.getInt("id"), rs.getString("name"));
            }
            return null;
        }
    }

    // Все команды
    public List<Team> findAll(Connection conn) throws SQLException {
        String sql = "SELECT id, name FROM Team";
        List<Team> teams = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                teams.add(new Team(rs.getInt("id"), rs.getString("name")));
            }
        }
        return teams;
    }

    // Обновление
    public void update(Connection conn, Team team) throws SQLException {
        String sql = "UPDATE Team SET name = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, team.getName());
            ps.setInt(2, team.getId());
            ps.executeUpdate();
        }
    }

    // Удаление
    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Team WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Пагинация (LIMIT и OFFSET) В SQL пагинация реализуется с помощью LIMIT (сколько записей взять) и OFFSET (сколько пропустить)
    public List<Team> findAll(Connection conn, int limit, int offset) throws SQLException {
        String sql = "SELECT id, name FROM Team LIMIT ? OFFSET ?";
        List<Team> teams = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                teams.add(new Team(rs.getInt("id"), rs.getString("name")));
            }
        }
        return teams;
    }
}