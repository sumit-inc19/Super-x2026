package com.cricketmanagement.model;

public class Match {

    private String matchId;
    private String team1;
    private String team2;
    private String date;
    private String time;
    private String venue;
    private String status;
    private String tournament;

    public Match() {}

    public Match(String matchId, String team1, String team2, String date, String venue) {
        this.matchId = matchId;
        this.team1 = team1;
        this.team2 = team2;
        this.date = date;
        this.venue = venue;
    }

    public String getMatchId()     { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public String getTeam1()       { return team1; }
    public void setTeam1(String team1) { this.team1 = team1; }

    public String getTeam2()       { return team2; }
    public void setTeam2(String team2) { this.team2 = team2; }

    public String getDate()        { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime()        { return time; }
    public void setTime(String time) { this.time = time; }

    public String getVenue()       { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getStatus()      { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTournament()  { return tournament; }
    public void setTournament(String tournament) { this.tournament = tournament; }

    @Override
    public String toString() {
        return team1 + " vs " + team2 + " (" + date + ")";
    }
}
