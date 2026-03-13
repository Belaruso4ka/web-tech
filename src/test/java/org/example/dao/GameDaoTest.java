package org.example.dao;

import org.example.entity.Game;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameDaoTest {
    private Connection connection;
    private GameDao gameDao;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        gameDao = new GameDao();

        try (Statement st = connection.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        } catch (SQLException e) {}

        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE Team (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100))");
            st.execute("CREATE TABLE Tournament (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(200), start_date DATE)");
            st.execute("CREATE TABLE Game (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "tournament_id INT, " +
                    "team1_id INT, " +
                    "team2_id INT, " +
                    "game_date DATETIME, " +
                    "FOREIGN KEY (tournament_id) REFERENCES Tournament(id), " +
                    "FOREIGN KEY (team1_id) REFERENCES Team(id), " +
                    "FOREIGN KEY (team2_id) REFERENCES Team(id))");

            st.execute("INSERT INTO Team (name) VALUES ('Team A'), ('Team B'), ('Team C')");
            st.execute("INSERT INTO Tournament (name, start_date) VALUES ('Tournament 1', '2025-01-01'), ('Tournament 2', '2025-02-01')");
            st.execute("INSERT INTO Game (tournament_id, team1_id, team2_id, game_date) VALUES " +
                    "(1, 1, 2, '2025-01-15 15:00:00'), " +
                    "(1, 2, 3, '2025-01-20 16:30:00'), " +
                    "(2, 1, 3, '2025-02-10 14:00:00')");
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void testFindAll() throws SQLException {
        List<Game> games = gameDao.findAll(connection);
        assertEquals(3, games.size());
    }

    @Test
    void testFindById() throws SQLException {
        Game game = gameDao.findById(connection, 1);
        assertNotNull(game);
        assertEquals(1, game.getTournamentId());
        assertEquals(1, game.getTeam1Id());
        assertEquals(2, game.getTeam2Id());
        assertEquals(LocalDateTime.of(2025, 1, 15, 15, 0), game.getGameDate());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Game game = gameDao.findById(connection, 999);
        assertNull(game);
    }

    @Test
    void testSave() throws SQLException {
        Game newGame = new Game();
        newGame.setTournamentId(2);
        newGame.setTeam1Id(2);
        newGame.setTeam2Id(3);
        newGame.setGameDate(LocalDateTime.of(2025, 3, 1, 18, 0));
        Game saved = gameDao.save(connection, newGame);
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);

        Game found = gameDao.findById(connection, saved.getId());
        assertEquals(2, found.getTournamentId());
        assertEquals(2, found.getTeam1Id());
        assertEquals(3, found.getTeam2Id());
        assertEquals(LocalDateTime.of(2025, 3, 1, 18, 0), found.getGameDate());
    }

    @Test
    void testUpdate() throws SQLException {
        Game game = gameDao.findById(connection, 1);
        game.setTournamentId(2);
        game.setTeam1Id(3);
        game.setTeam2Id(1);
        game.setGameDate(LocalDateTime.of(2025, 4, 1, 12, 0));
        gameDao.update(connection, game);

        Game updated = gameDao.findById(connection, 1);
        assertEquals(2, updated.getTournamentId());
        assertEquals(3, updated.getTeam1Id());
        assertEquals(1, updated.getTeam2Id());
        assertEquals(LocalDateTime.of(2025, 4, 1, 12, 0), updated.getGameDate());
    }

    @Test
    void testDelete() throws SQLException {
        gameDao.delete(connection, 1);
        Game game = gameDao.findById(connection, 1);
        assertNull(game);
    }

    @Test
    void testPagination() throws SQLException {
        for (int i = 1; i <= 5; i++) {
            Game g = new Game();
            g.setTournamentId(1);
            g.setTeam1Id(1);
            g.setTeam2Id(2);
            g.setGameDate(LocalDateTime.now().plusDays(i));
            gameDao.save(connection, g);
        }
        List<Game> firstPage = gameDao.findAll(connection, 3, 0);
        assertEquals(3, firstPage.size());
        List<Game> secondPage = gameDao.findAll(connection, 3, 3);
        assertEquals(3, secondPage.size());
        List<Game> thirdPage = gameDao.findAll(connection, 3, 6);
        assertEquals(2, thirdPage.size());
    }
}