package com.cricketmanagement.controller;

import com.cricketmanagement.dao.AuthDAO;
import com.cricketmanagement.dao.PerformanceDAO;
import com.cricketmanagement.model.MatchParticipation;
import com.cricketmanagement.view.PlayerAnalyticsView;
import javafx.scene.control.Alert;

import java.util.List;

public class PlayerAnalyticsController {

    private final PerformanceDAO perfDAO = new PerformanceDAO();
    private PlayerAnalyticsView view;

    public void setView(PlayerAnalyticsView view) {
        this.view = view;
    }

    public void loadAnalytics() {
        String uid = AuthDAO.getCurrentUser().getUid();

        try {
            List<MatchParticipation> perfList = perfDAO.getPlayerPerformances(uid);

            int matchCount   = perfList.size();
            int totalRuns    = 0;
            int totalBalls   = 0;
            int totalWickets = 0;
            int highestScore = 0;

            for (MatchParticipation perf : perfList) {
                totalRuns    = totalRuns    + perf.getRuns();
                totalBalls   = totalBalls   + perf.getBallsFaced();
                totalWickets = totalWickets + perf.getWickets();

                if (perf.getRuns() > highestScore) {
                    highestScore = perf.getRuns();
                }
            }

            double battingAverage = 0.0;
            if (matchCount > 0) {
                battingAverage = (double) totalRuns / matchCount;
            }

            double strikeRate = 0.0;
            if (totalBalls > 0) {
                strikeRate = ((double) totalRuns / totalBalls) * 100.0;
            }

            if (view != null) {
                view.updateStats(matchCount, totalRuns, battingAverage, strikeRate, totalWickets, highestScore);
                view.updateChart(perfList);
            }

        } catch (Exception error) {
            new Alert(Alert.AlertType.ERROR, "Could not load analytics: " + error.getMessage()).showAndWait();
        }
    }
}
