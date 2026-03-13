package org.example.dao;

import org.example.entity.GameResult;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameResultDao {

    public GameResult save(Connection conn, GameResult result) throws SQLException {
        String sql = "INSERT INTO GameResult (game_id, winner_team_id, score) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, result.getGameId());
            if (result.getWinnerTeamId() == 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, result.getWinnerTeamId());
            }
            ps.setString(3, result.getScore());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                result.setId(rs.getInt(1));
            }
            return result;
        }
    }

    public GameResult findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, game_id, winner_team_id, score FROM GameResult WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                GameResult result = new GameResult();
                result.setId(rs.getInt("id"));
                result.setGameId(rs.getInt("game_id"));
                result.setWinnerTeamId(rs.getInt("winner_team_id"));
                result.setScore(rs.getString("score"));
                return result;
            }
            return null;
        }
    }

    public List<GameResult> findAll(Connection conn) throws SQLException {
        String sql = "SELECT id, game_id, winner_team_id, score FROM GameResult";
        List<GameResult> results = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                GameResult result = new GameResult();
                result.setId(rs.getInt("id"));
                result.setGameId(rs.getInt("game_id"));
                result.setWinnerTeamId(rs.getInt("winner_team_id"));
                result.setScore(rs.getString("score"));
                results.add(result);
            }
        }
        return results;
    }

    public void update(Connection conn, GameResult result) throws SQLException {
        String sql = "UPDATE GameResult SET game_id = ?, winner_team_id = ?, score = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, result.getGameId());
            if (result.getWinnerTeamId() == 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, result.getWinnerTeamId());
            }
            ps.setString(3, result.getScore());
            ps.setInt(4, result.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM GameResult WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Пагинация
    public List<GameResult> findAll(Connection conn, int limit, int offset) throws SQLException {
        String sql = "SELECT id, game_id, winner_team_id, score FROM GameResult LIMIT ? OFFSET ?";
        List<GameResult> results = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                GameResult result = new GameResult();
                result.setId(rs.getInt("id"));
                result.setGameId(rs.getInt("game_id"));
                result.setWinnerTeamId(rs.getInt("winner_team_id"));
                result.setScore(rs.getString("score"));
                results.add(result);
            }
        }
        return results;
    }
}