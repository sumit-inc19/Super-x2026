package com.cricketmanagement.model;

public class MatchParticipation {

    private String performanceId;
    private String playerId;
    private String matchId;

    // Batting
    private int runs;
    private int ballsFaced;
    private int fours;
    private int sixes;

    // Bowling
    private int wickets;
    private double overs;
    private int runsConceded;

    // Fielding
    private int catches;

    public MatchParticipation() {}

    public MatchParticipation(String performanceId, String playerId, String matchId) {
        this.performanceId = performanceId;
        this.playerId = playerId;
        this.matchId = matchId;
    }

    public String getPerformanceId() { return performanceId; }
    public void setPerformanceId(String performanceId) { this.performanceId = performanceId; }

    public String getPlayerId()   { return playerId; }
    public void setPlayerId(String playerId) { this.playerId = playerId; }

    public String getMatchId()    { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public int getRuns()          { return runs; }
    public void setRuns(int runs) { this.runs = runs; }

    public int getBallsFaced()    { return ballsFaced; }
    public void setBallsFaced(int ballsFaced) { this.ballsFaced = ballsFaced; }

    public int getFours()         { return fours; }
    public void setFours(int fours) { this.fours = fours; }

    public int getSixes()         { return sixes; }
    public void setSixes(int sixes) { this.sixes = sixes; }

    public int getWickets()       { return wickets; }
    public void setWickets(int wickets) { this.wickets = wickets; }

    public double getOvers()      { return overs; }
    public void setOvers(double overs) { this.overs = overs; }

    public int getRunsConceded()  { return runsConceded; }
    public void setRunsConceded(int runsConceded) { this.runsConceded = runsConceded; }

    public int getCatches()       { return catches; }
    public void setCatches(int catches) { this.catches = catches; }
}
