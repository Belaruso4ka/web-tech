package org.example.dao;

import org.example.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerDaoTest {
    private Connection connection;
    private PlayerDao playerDao;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        playerDao = new PlayerDao();

        try (Statement st = connection.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        } catch (SQLException e) {}

        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE Team (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100))");
            st.execute("CREATE TABLE Player (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100), " +
                    "team_id INT, " +
                    "FOREIGN KEY (team_id) REFERENCES Team(id))");
            st.execute("INSERT INTO Team (name) VALUES ('Team A'), ('Team B')");
            st.execute("INSERT INTO Player (name, team_id) VALUES ('Player 1', 1), ('Player 2', 1), ('Player 3', 2)");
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
        List<Player> players = playerDao.findAll(connection);
        assertEquals(3, players.size());
    }

    @Test
    void testFindById() throws SQLException {
        Player player = playerDao.findById(connection, 1);
        assertNotNull(player);
        assertEquals("Player 1", player.getName());
        assertEquals(1, player.getTeamId());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Player player = playerDao.findById(connection, 999);
        assertNull(player);
    }

    @Test
    void testSave() throws SQLException {
        Player newPlayer = new Player();
        newPlayer.setName("New Player");
        newPlayer.setTeamId(2);
        Player saved = playerDao.save(connection, newPlayer);
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);

        Player found = playerDao.findById(connection, saved.getId());
        assertEquals("New Player", found.getName());
        assertEquals(2, found.getTeamId());
    }

    @Test
    void testSaveWithNullTeam() throws SQLException {
        Player newPlayer = new Player();
        newPlayer.setName("No Team");
        Player saved = playerDao.save(connection, newPlayer);
        assertNotNull(saved);
        Player found = playerDao.findById(connection, saved.getId());
        assertEquals(0, found.getTeamId());
    }

    @Test
    void testUpdate() throws SQLException {
        Player player = playerDao.findById(connection, 1);
        player.setName("Updated Name");
        player.setTeamId(2);
        playerDao.update(connection, player);

        Player updated = playerDao.findById(connection, 1);
        assertEquals("Updated Name", updated.getName());
        assertEquals(2, updated.getTeamId());
    }

    @Test
    void testDelete() throws SQLException {
        playerDao.delete(connection, 1);
        Player player = playerDao.findById(connection, 1);
        assertNull(player);
    }

    @Test
    void testPagination() throws SQLException {
        for (int i = 1; i <= 5; i++) {
            Player p = new Player();
            p.setName("Page Player " + i);
            p.setTeamId(1);
            playerDao.save(connection, p);
        }
        List<Player> firstPage = playerDao.findAll(connection, 3, 0);
        assertEquals(3, firstPage.size());

        List<Player> secondPage = playerDao.findAll(connection, 3, 3);
        assertEquals(3, secondPage.size());

        List<Player> thirdPage = playerDao.findAll(connection, 3, 6);
        assertEquals(2, thirdPage.size());
    }
}