package org.example.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Game {
    private int id;
    private int tournamentId;
    private int team1Id;
    private int team2Id;
    private LocalDateTime gameDate;

    // геттеры/сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public int getTeam1Id() { return team1Id; }
    public void setTeam1Id(int team1Id) { this.team1Id = team1Id; }
    public int getTeam2Id() { return team2Id; }
    public void setTeam2Id(int team2Id) { this.team2Id = team2Id; }
    public LocalDateTime getGameDate() { return gameDate; }
    public void setGameDate(LocalDateTime gameDate) { this.gameDate = gameDate; }
}