package org.example.dao;

import org.example.entity.Game;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameDao {

    public Game save(Connection conn, Game game) throws SQLException {
        String sql = "INSERT INTO Game (tournament_id, team1_id, team2_id, game_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, game.getTournamentId());
            ps.setInt(2, game.getTeam1Id());
            ps.setInt(3, game.getTeam2Id());
            // LocalDateTime -> Timestamp
            ps.setTimestamp(4, Timestamp.valueOf(game.getGameDate()));
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                game.setId(rs.getInt(1));
            }
            return game;
        }
    }

    public Game findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, tournament_id, team1_id, team2_id, game_date FROM Game WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Game game = new Game();
                game.setId(rs.getInt("id"));
                game.setTournamentId(rs.getInt("tournament_id"));
                game.setTeam1Id(rs.getInt("team1_id"));
                game.setTeam2Id(rs.getInt("team2_id"));
                Timestamp ts = rs.getTimestamp("game_date");
                if (ts != null) {
                    game.setGameDate(ts.toLocalDateTime());
                }
                return game;
            }
            return null;
        }
    }

    public List<Game> findAll(Connection conn) throws SQLException {
        String sql = "SELECT id, tournament_id, team1_id, team2_id, game_date FROM Game";
        List<Game> games = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Game game = new Game();
                game.setId(rs.getInt("id"));
                game.setTournamentId(rs.getInt("tournament_id"));
                game.setTeam1Id(rs.getInt("team1_id"));
                game.setTeam2Id(rs.getInt("team2_id"));
                Timestamp ts = rs.getTimestamp("game_date");
                if (ts != null) {
                    game.setGameDate(ts.toLocalDateTime());
                }
                games.add(game);
            }
        }
        return games;
    }

    public void update(Connection conn, Game game) throws SQLException {
        String sql = "UPDATE Game SET tournament_id = ?, team1_id = ?, team2_id = ?, game_date = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, game.getTournamentId());
            ps.setInt(2, game.getTeam1Id());
            ps.setInt(3, game.getTeam2Id());
            ps.setTimestamp(4, Timestamp.valueOf(game.getGameDate()));
            ps.setInt(5, game.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Game WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Пагинация для Game
    public List<Game> findAll(Connection conn, int limit, int offset) throws SQLException {
        String sql = "SELECT id, tournament_id, team1_id, team2_id, game_date FROM Game LIMIT ? OFFSET ?";
        List<Game> games = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Game game = new Game();
                game.setId(rs.getInt("id"));
                game.setTournamentId(rs.getInt("tournament_id"));
                game.setTeam1Id(rs.getInt("team1_id"));
                game.setTeam2Id(rs.getInt("team2_id"));
                Timestamp ts = rs.getTimestamp("game_date");
                if (ts != null) {
                    game.setGameDate(ts.toLocalDateTime());
                }
                games.add(game);
            }
        }
        return games;
    }
}