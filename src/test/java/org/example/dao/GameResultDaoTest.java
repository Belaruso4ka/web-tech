package org.example.dao;

import org.example.entity.Game;
import org.example.entity.GameResult;
import org.example.entity.Tournament;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameResultDaoTest {
    private Connection connection;
    private GameResultDao gameResultDao;
    private GameDao gameDao;
    private TournamentDao tournamentDao;
    private int tournamentId;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        gameResultDao = new GameResultDao();
        gameDao = new GameDao();
        tournamentDao = new TournamentDao();

        try (Statement st = connection.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        } catch (SQLException e) {
            // ignore
        }

        try (Statement st = connection.createStatement()) {
            // Создаём таблицы
            st.execute("CREATE TABLE Team (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100))");
            st.execute("CREATE TABLE Tournament (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(200), " +
                    "start_date DATE)");
            st.execute("CREATE TABLE Game (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "tournament_id INT, " +
                    "team1_id INT, " +
                    "team2_id INT, " +
                    "game_date DATETIME, " +
                    "FOREIGN KEY (tournament_id) REFERENCES Tournament(id), " +
                    "FOREIGN KEY (team1_id) REFERENCES Team(id), " +
                    "FOREIGN KEY (team2_id) REFERENCES Team(id))");
            st.execute("CREATE TABLE GameResult (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "game_id INT UNIQUE, " +
                    "winner_team_id INT, " +
                    "score VARCHAR(50), " +
                    "FOREIGN KEY (game_id) REFERENCES Game(id), " +
                    "FOREIGN KEY (winner_team_id) REFERENCES Team(id))");

            // Вставляем команды
            st.execute("INSERT INTO Team (name) VALUES ('Team A'), ('Team B'), ('Team C')");

            // Вставляем турнир
            Tournament tournament = new Tournament();
            tournament.setName("Test Tournament");
            tournament.setStartDate(LocalDate.of(2025, 1, 1));
            tournament = tournamentDao.save(connection, tournament);
            tournamentId = tournament.getId();

            // Создаём игры через GameDao
            Game game1 = new Game();
            game1.setTournamentId(tournamentId);
            game1.setTeam1Id(1);
            game1.setTeam2Id(2);
            game1.setGameDate(LocalDateTime.now());
            game1 = gameDao.save(connection, game1);

            Game game2 = new Game();
            game2.setTournamentId(tournamentId);
            game2.setTeam1Id(2);
            game2.setTeam2Id(3);
            game2.setGameDate(LocalDateTime.now());
            game2 = gameDao.save(connection, game2);

            Game game3 = new Game();
            game3.setTournamentId(tournamentId);
            game3.setTeam1Id(1);
            game3.setTeam2Id(3);
            game3.setGameDate(LocalDateTime.now());
            game3 = gameDao.save(connection, game3);

            // Вставляем результаты игр
            GameResult r1 = new GameResult();
            r1.setGameId(game1.getId());
            r1.setWinnerTeamId(1);
            r1.setScore("3-1");
            gameResultDao.save(connection, r1);

            GameResult r2 = new GameResult();
            r2.setGameId(game2.getId());
            r2.setWinnerTeamId(2);
            r2.setScore("2-0");
            gameResultDao.save(connection, r2);

            GameResult r3 = new GameResult();
            r3.setGameId(game3.getId());
            r3.setWinnerTeamId(1);
            r3.setScore("1-0");
            gameResultDao.save(connection, r3);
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
        List<GameResult> results = gameResultDao.findAll(connection);
        assertEquals(3, results.size());
    }

    @Test
    void testFindById() throws SQLException {
        GameResult result = gameResultDao.findById(connection, 1);
        assertNotNull(result);
        assertTrue(result.getGameId() > 0);
        assertEquals(1, result.getWinnerTeamId());
        assertEquals("3-1", result.getScore());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        GameResult result = gameResultDao.findById(connection, 999);
        assertNull(result);
    }

    @Test
    void testSave() throws SQLException {
        Game newGame = new Game();
        newGame.setTournamentId(tournamentId);
        newGame.setTeam1Id(2);
        newGame.setTeam2Id(1);
        newGame.setGameDate(LocalDateTime.now());
        newGame = gameDao.save(connection, newGame);

        GameResult newResult = new GameResult();
        newResult.setGameId(newGame.getId());
        newResult.setWinnerTeamId(2);
        newResult.setScore("5-2");
        GameResult saved = gameResultDao.save(connection, newResult);
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);

        GameResult found = gameResultDao.findById(connection, saved.getId());
        assertEquals(newGame.getId(), found.getGameId());
        assertEquals(2, found.getWinnerTeamId());
        assertEquals("5-2", found.getScore());
    }

    @Test
    void testSaveWithNullWinner() throws SQLException {
        Game newGame = new Game();
        newGame.setTournamentId(tournamentId);
        newGame.setTeam1Id(1);
        newGame.setTeam2Id(2);
        newGame.setGameDate(LocalDateTime.now());
        newGame = gameDao.save(connection, newGame);

        GameResult newResult = new GameResult();
        newResult.setGameId(newGame.getId());
        newResult.setWinnerTeamId(0); // NULL
        newResult.setScore("2-2");
        GameResult saved = gameResultDao.save(connection, newResult);
        assertNotNull(saved);

        GameResult found = gameResultDao.findById(connection, saved.getId());
        assertEquals(0, found.getWinnerTeamId());
    }

    @Test
    void testUpdate() throws SQLException {
        GameResult result = gameResultDao.findById(connection, 1);
        result.setWinnerTeamId(2);
        result.setScore("4-2");
        gameResultDao.update(connection, result);

        GameResult updated = gameResultDao.findById(connection, 1);
        assertEquals(2, updated.getWinnerTeamId());
        assertEquals("4-2", updated.getScore());
    }

    @Test
    void testDelete() throws SQLException {
        gameResultDao.delete(connection, 1);
        GameResult result = gameResultDao.findById(connection, 1);
        assertNull(result);
    }

    @Test
    void testPagination() throws SQLException {
        for (int i = 1; i <= 5; i++) {
            Game g = new Game();
            g.setTournamentId(tournamentId);
            g.setTeam1Id(1);
            g.setTeam2Id(2);
            g.setGameDate(LocalDateTime.now());
            g = gameDao.save(connection, g);
            GameResult gr = new GameResult();
            gr.setGameId(g.getId());
            gr.setWinnerTeamId(1);
            gr.setScore(i + "-0");
            gameResultDao.save(connection, gr);
        }
        // Всего теперь 3 + 5 = 8 результатов
        List<GameResult> firstPage = gameResultDao.findAll(connection, 3, 0);
        assertEquals(3, firstPage.size());

        List<GameResult> secondPage = gameResultDao.findAll(connection, 3, 3);
        assertEquals(3, secondPage.size());

        List<GameResult> thirdPage = gameResultDao.findAll(connection, 3, 6);
        assertEquals(2, thirdPage.size());
    }
}