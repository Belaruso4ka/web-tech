-- Удаление таблиц, если существуют
DROP TABLE IF EXISTS GameResult;
DROP TABLE IF EXISTS Game;
DROP TABLE IF EXISTS Player;
DROP TABLE IF EXISTS Tournament;
DROP TABLE IF EXISTS Team;

-- Создание таблиц
CREATE TABLE Team (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE Tournament (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    start_date DATE NOT NULL
);

CREATE TABLE Player (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    team_id INT,
    FOREIGN KEY (team_id) REFERENCES Team(id) ON DELETE SET NULL
);

CREATE TABLE Game (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tournament_id INT NOT NULL,
    team1_id INT NOT NULL,
    team2_id INT NOT NULL,
    game_date DATETIME,
    FOREIGN KEY (tournament_id) REFERENCES Tournament(id) ON DELETE CASCADE,
    FOREIGN KEY (team1_id) REFERENCES Team(id),
    FOREIGN KEY (team2_id) REFERENCES Team(id)
);

CREATE TABLE GameResult (
    id INT AUTO_INCREMENT PRIMARY KEY,
    game_id INT UNIQUE,
    winner_team_id INT,
    score VARCHAR(50),
    FOREIGN KEY (game_id) REFERENCES Game(id) ON DELETE CASCADE,
    FOREIGN KEY (winner_team_id) REFERENCES Team(id)
);

-- Начальные данные (DML)
INSERT INTO Team (name) VALUES ('Red Warriors'), ('Blue Dragons'), ('Green Eagles');
INSERT INTO Tournament (name, start_date) VALUES ('Summer Cup', '2025-06-01');
INSERT INTO Tournament (name, start_date) VALUES ('Winter Tournament', '2025-12-05');
INSERT INTO Player (name, team_id) VALUES ('John Doe', 1), ('Mike Smith', 1), ('Anna Lee', 2);
INSERT INTO Game (tournament_id, team1_id, team2_id, game_date) VALUES (1, 1, 2, '2025-06-10 15:00:00');
INSERT INTO GameResult (game_id, winner_team_id, score) VALUES (1, 1, '3-1');