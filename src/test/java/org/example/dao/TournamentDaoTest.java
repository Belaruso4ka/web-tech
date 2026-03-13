package org.example.dao;

import org.example.entity.Tournament;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TournamentDaoTest {
    private Connection connection;
    private TournamentDao tournamentDao;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        tournamentDao = new TournamentDao();

        try (Statement st = connection.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        } catch (SQLException e) {}

        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE Tournament (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(200), " +
                    "start_date DATE)");
            st.execute("INSERT INTO Tournament (name, start_date) VALUES " +
                    "('Summer Cup', '2025-06-01'), " +
                    "('Winter Tournament', '2025-12-05'), " +
                    "('Spring Championship', '2025-03-15')");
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
        List<Tournament> tournaments = tournamentDao.findAll(connection);
        assertEquals(3, tournaments.size());
    }

    @Test
    void testFindAllSortedByDate() throws SQLException {
        List<Tournament> tournaments = tournamentDao.findAllSortedByDate(connection);
        assertEquals(3, tournaments.size());
        assertEquals("Spring Championship", tournaments.get(0).getName());
        assertEquals("Summer Cup", tournaments.get(1).getName());
        assertEquals("Winter Tournament", tournaments.get(2).getName());
    }

    @Test
    void testFindById() throws SQLException {
        Tournament tournament = tournamentDao.findById(connection, 1);
        assertNotNull(tournament);
        assertEquals("Summer Cup", tournament.getName());
    }

    @Test
    void testFindByIdNotFound() throws SQLException {
        Tournament tournament = tournamentDao.findById(connection, 999);
        assertNull(tournament);
    }

    @Test
    void testSave() throws SQLException {
        Tournament newTournament = new Tournament();
        newTournament.setName("Autumn Tournament");
        newTournament.setStartDate(LocalDate.of(2025, 9, 15));
        Tournament saved = tournamentDao.save(connection, newTournament);
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);

        Tournament found = tournamentDao.findById(connection, saved.getId());
        assertEquals("Autumn Tournament", found.getName());
        assertEquals(LocalDate.of(2025, 9, 15), found.getStartDate());
    }

    @Test
    void testUpdate() throws SQLException {
        Tournament tournament = tournamentDao.findById(connection, 1);
        tournament.setName("Updated Summer");
        tournament.setStartDate(LocalDate.of(2025, 7, 1));
        tournamentDao.update(connection, tournament);

        Tournament updated = tournamentDao.findById(connection, 1);
        assertEquals("Updated Summer", updated.getName());
        assertEquals(LocalDate.of(2025, 7, 1), updated.getStartDate());
    }

    @Test
    void testDelete() throws SQLException {
        tournamentDao.delete(connection, 1);
        Tournament tournament = tournamentDao.findById(connection, 1);
        assertNull(tournament);
    }

    @Test
    void testPagination() throws SQLException {
        for (int i = 1; i <= 5; i++) {
            Tournament t = new Tournament();
            t.setName("Extra " + i);
            t.setStartDate(LocalDate.of(2025, i, 1));
            tournamentDao.save(connection, t);
        }
        List<Tournament> firstPage = tournamentDao.findAll(connection, 3, 0);
        assertEquals(3, firstPage.size());
        List<Tournament> secondPage = tournamentDao.findAll(connection, 3, 3);
        assertEquals(3, secondPage.size());
        List<Tournament> thirdPage = tournamentDao.findAll(connection, 3, 6);
        assertEquals(2, thirdPage.size());
    }
}