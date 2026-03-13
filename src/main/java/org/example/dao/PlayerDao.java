package org.example.dao;

import org.example.entity.Player;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDao {

    // CREATE
    public Player save(Connection conn, Player player) throws SQLException {
        String sql = "INSERT INTO Player (name, team_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, player.getName());
            if (player.getTeamId() == 0) {
                ps.setNull(2, Types.INTEGER); // если команда не указана
            } else {
                ps.setInt(2, player.getTeamId());
            }
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                player.setId(rs.getInt(1));
            }
            return player;
        }
    }

    // READ by id
    public Player findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, name, team_id FROM Player WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setTeamId(rs.getInt("team_id")); // если NULL, вернёт 0 (нужно обработать в сеттере)
                return player;
            }
            return null;
        }
    }

    // READ all
    public List<Player> findAll(Connection conn) throws SQLException {
        String sql = "SELECT id, name, team_id FROM Player";
        List<Player> players = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setTeamId(rs.getInt("team_id"));
                players.add(player);
            }
        }
        return players;
    }

    // UPDATE
    public void update(Connection conn, Player player) throws SQLException {
        String sql = "UPDATE Player SET name = ?, team_id = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, player.getName());
            if (player.getTeamId() == 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, player.getTeamId());
            }
            ps.setInt(3, player.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Player WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Пагинация для Player
    public List<Player> findAll(Connection conn, int limit, int offset) throws SQLException {
        String sql = "SELECT id, name, team_id FROM Player LIMIT ? OFFSET ?";
        List<Player> players = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Player player = new Player();
                player.setId(rs.getInt("id"));
                player.setName(rs.getString("name"));
                player.setTeamId(rs.getInt("team_id"));
                players.add(player);
            }
        }
        return players;
    }
}