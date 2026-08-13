package com.cricketmanagement.controller;

import com.cricketmanagement.dao.AuthDAO;
import com.cricketmanagement.dao.CricketApiDAO;
import com.cricketmanagement.dao.MatchDAO;
import com.cricketmanagement.dao.PerformanceDAO;
import com.cricketmanagement.model.Match;
import com.cricketmanagement.model.MatchParticipation;

import java.util.List;
import java.util.UUID;

public class MatchController {

    private final MatchDAO matchDAO      = new MatchDAO();
    private final CricketApiDAO apiDAO   = new CricketApiDAO();
    private final PerformanceDAO perfDAO = new PerformanceDAO();

    // Simple methods — views start their own background thread and call these

    public void addMatch(Match match) throws Exception {
        if (match.getMatchId() == null || match.getMatchId().isEmpty()) {
            match.setMatchId(UUID.randomUUID().toString());
        }
        matchDAO.addMatch(match);
    }

    public void updateMatch(Match match) throws Exception {
        matchDAO.updateMatch(match);
    }

    public void deleteMatch(String matchId) throws Exception {
        matchDAO.deleteMatch(matchId);
    }

    public List<Match> getAllMatches() throws Exception {
        return matchDAO.getAllMatches();
    }

    public List<Match> getCurrentMatches() throws Exception {
        return apiDAO.getCurrentMatches();
    }

    public List<Match> getUpcomingMatches() throws Exception {
        return apiDAO.getUpcomingMatches();
    }

    public void addPerformance(MatchParticipation perf) throws Exception {
        if (perf.getPerformanceId() == null || perf.getPerformanceId().isEmpty()) {
            perf.setPerformanceId(UUID.randomUUID().toString());
        }
        if (perf.getPlayerId() == null) {
            perf.setPlayerId(AuthDAO.getCurrentUser().getUid());
        }
        perfDAO.addPerformance(perf);
    }
}
