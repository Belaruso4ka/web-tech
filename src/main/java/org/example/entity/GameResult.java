package org.example.entity;

public class GameResult {
    private int id;
    private int gameId;
    private int winnerTeamId;
    private String score;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getScore() { return score; }
    public void setScore(String score) { this.score = score; }
    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }
    public int getWinnerTeamId() { return winnerTeamId; }
    public void setWinnerTeamId(int winnerTeamId) { this.winnerTeamId = winnerTeamId; }
}