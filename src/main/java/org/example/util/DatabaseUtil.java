package org.example.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseUtil {
    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("db.properties not found");
            }
            Properties props = new Properties();
            props.load(input);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
            String driver = props.getProperty("db.driver");
            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Ошибка загрузки конфигурации БД: " + e.getMessage());
        }
    }

    public static Connection getTestConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }


    public static void initDatabase() throws SQLException, IOException {
        try (Connection conn = getTestConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Создаём таблицы, если они не существуют (скрипт из init.sql)
            executeSqlScript(conn, "init.sql");

            // 2. Проверяем, есть ли данные в таблице Team
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Team");
            rs.next();
            int count = rs.getInt(1);
            if (count == 0) {
                // Вставляем начальные данные
                stmt.executeUpdate("INSERT INTO Team (name) VALUES ('Red Warriors'), ('Blue Dragons'), ('Green Eagles')");
                stmt.executeUpdate("INSERT INTO Tournament (name, start_date) VALUES ('Summer Cup', '2025-06-01'), ('Winter Tournament', '2025-12-05')");
                stmt.executeUpdate("INSERT INTO Player (name, team_id) VALUES ('John Doe', 1), ('Mike Smith', 1), ('Anna Lee', 2)");
                stmt.executeUpdate("INSERT INTO Game (tournament_id, team1_id, team2_id, game_date) VALUES (1, 1, 2, '2025-06-10 15:00:00')");
                stmt.executeUpdate("INSERT INTO GameResult (game_id, winner_team_id, score) VALUES (1, 1, '3-1')");
            }
        }
    }


    private static void executeSqlScript(Connection conn, String resourceName) throws IOException, SQLException {
        try (InputStream is = DatabaseUtil.class.getClassLoader().getResourceAsStream(resourceName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            String[] queries = sb.toString().split(";");
            try (Statement stmt = conn.createStatement()) {
                for (String query : queries) {
                    String trimmed = query.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
        }
    }
}