package org.example.dao;

import org.example.entity.Team;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TeamDaoTest {
    private Connection connection;
    private TeamDao teamDao;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        teamDao = new TeamDao();

        // Очищаем базу от всех объектов предыдущих тестов
        try (Statement st = connection.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        } catch (SQLException e) {
            // если база пуста, игнорируем
        }

        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE Team (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100))");
            st.execute("INSERT INTO Team (name) VALUES ('Team A'), ('Team B')");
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
        List<Team> teams = teamDao.findAll(connection);
        assertEquals(2, teams.size());
    }

    @Test
    void testFindById() throws SQLException {
        Team team = teamDao.findById(connection, 1);
        assertNotNull(team);
        assertEquals("Team A", team.getName());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Team team = teamDao.findById(connection, 999);
        assertNull(team);
    }

    @Test
    void testSave() throws SQLException {
        Team newTeam = new Team();
        newTeam.setName("Team C");
        Team saved = teamDao.save(connection, newTeam);
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);

        Team found = teamDao.findById(connection, saved.getId());
        assertEquals("Team C", found.getName());
    }

    @Test
    void testUpdate() throws SQLException {
        Team team = teamDao.findById(connection, 1);
        team.setName("Updated A");
        teamDao.update(connection, team);

        Team updated = teamDao.findById(connection, 1);
        assertEquals("Updated A", updated.getName());
    }

    @Test
    void testDelete() throws SQLException {
        teamDao.delete(connection, 1);
        Team team = teamDao.findById(connection, 1);
        assertNull(team);
    }

    @Test
    void testPagination() throws SQLException {
        for (int i = 1; i <= 3; i++) {
            Team t = new Team();
            t.setName("Extra " + i);
            teamDao.save(connection, t);
        }
        List<Team> firstPage = teamDao.findAll(connection, 2, 0);
        assertEquals(2, firstPage.size());
        List<Team> secondPage = teamDao.findAll(connection, 2, 2);
        assertEquals(2, secondPage.size());
        List<Team> thirdPage = teamDao.findAll(connection, 2, 4);
        assertEquals(1, thirdPage.size());
    }
}