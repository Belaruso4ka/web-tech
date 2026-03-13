package org.example;

import org.example.dao.TeamDao;
import org.example.entity.Team;
import org.example.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // Инициализация базы данных (создание таблиц и начальных данных)
            DatabaseUtil.initDatabase();
        } catch (Exception e) {
            System.err.println("Ошибка инициализации базы данных:");
            e.printStackTrace();
            return;
        }

        try (Connection conn = DatabaseUtil.getTestConnection()) {
            TeamDao teamDao = new TeamDao();

            // Проверяем подключение и выводим все команды
            List<Team> teams = teamDao.findAll(conn);
            System.out.println("Список команд:");
            teams.forEach(t -> System.out.println(t.getId() + " - " + t.getName()));

            // Пример пагинации
            Scanner scanner = new Scanner(System.in);
            System.out.print("Введите количество записей на странице: ");
            int limit = scanner.nextInt();
            System.out.print("Введите номер первой записи (начиная с 0): ");
            int offset = scanner.nextInt();

            List<Team> page = teamDao.findAll(conn, limit, offset);
            System.out.println("Результат пагинации:");
            page.forEach(t -> System.out.println(t.getId() + " - " + t.getName()));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}