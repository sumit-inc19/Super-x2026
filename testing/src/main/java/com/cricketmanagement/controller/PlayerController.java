package com.cricketmanagement.controller;

import com.cricketmanagement.dao.AuthDAO;
import com.cricketmanagement.dao.PerformanceDAO;
import com.cricketmanagement.dao.PlayerDAO;
import com.cricketmanagement.model.MatchParticipation;
import com.cricketmanagement.model.Player;
import com.cricketmanagement.view.*;
import javafx.scene.control.Alert;

import java.util.List;

public class PlayerController {

    private final PlayerDAO playerDAO    = new PlayerDAO();
    private final PerformanceDAO perfDAO = new PerformanceDAO();

    public void goToDashboard() {
        PlayerDashboardView view = new PlayerDashboardView(this);
        LoginView.primaryStage.setScene(view.getScene());
        loadDashboardStats(view);
    }

    public void loadDashboardStats(PlayerDashboardView view) {
        String uid = AuthDAO.getCurrentUser().getUid();

        try {
            List<MatchParticipation> perfList = perfDAO.getPlayerPerformances(uid);

            int matchCount   = perfList.size();
            int totalRuns    = 0;
            int totalWickets = 0;
            int totalBalls   = 0;

            for (MatchParticipation perf : perfList) {
                totalRuns    = totalRuns    + perf.getRuns();
                totalWickets = totalWickets + perf.getWickets();
                totalBalls   = totalBalls   + perf.getBallsFaced();
            }

            double battingAverage = 0.0;
            if (matchCount > 0) {
                battingAverage = (double) totalRuns / matchCount;
            }

            double strikeRate = 0.0;
            if (totalBalls > 0) {
                strikeRate = ((double) totalRuns / totalBalls) * 100.0;
            }

            view.updateStats(matchCount, totalRuns, totalWickets, battingAverage, strikeRate);

        } catch (Exception error) {
            // dashboard stays at "–" if the load fails
        }
    }

    public void goToProfile() {
        String uid = AuthDAO.getCurrentUser().getUid();

        try {
            Player player = playerDAO.getPlayer(uid);

            if (player == null) {
                player = new Player();
                player.setPlayerId(uid);
                player.setName(AuthDAO.getCurrentUser().getName());
                player.setEmail(AuthDAO.getCurrentUser().getEmail());
            }

            PlayerProfileController profileController = new PlayerProfileController(player);

            Runnable backToDashboard = new Runnable() {
                @Override
                public void run() {
                    goToDashboard();
                }
            };

            LoginView.primaryStage.setScene(
                    new PlayerProfileView(profileController, player).getScene(backToDashboard)
            );

        } catch (Exception error) {
            new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
        }
    }

    public void goToMatches() {
        Runnable backToDashboard = new Runnable() {
            @Override
            public void run() {
                goToDashboard();
            }
        };
        LoginView.primaryStage.setScene(
                new PlayerMatchesView(new MatchController()).getScene(backToDashboard)
        );
    }

    public void goToAnalytics() {
        PlayerAnalyticsController analyticsController = new PlayerAnalyticsController();
        PlayerAnalyticsView analyticsView = new PlayerAnalyticsView(analyticsController);
        analyticsController.setView(analyticsView);

        Runnable backToDashboard = new Runnable() {
            @Override
            public void run() {
                goToDashboard();
            }
        };

        LoginView.primaryStage.setScene(analyticsView.getScene(backToDashboard));
        analyticsController.loadAnalytics();
    }

    public void logout() {
        new AuthDAO().logout();
        LoginView.primaryStage.setScene(LoginView.loginScene);
    }
}
