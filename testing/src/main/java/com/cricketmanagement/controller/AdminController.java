package com.cricketmanagement.controller;

import com.cricketmanagement.dao.AuthDAO;
import com.cricketmanagement.dao.MatchDAO;
import com.cricketmanagement.dao.PerformanceDAO;
import com.cricketmanagement.dao.PlayerDAO;
import com.cricketmanagement.model.Player;
import com.cricketmanagement.view.*;

import java.util.List;

public class AdminController {

    private final PlayerDAO playerDAO    = new PlayerDAO();
    private final MatchDAO matchDAO      = new MatchDAO();
    private final PerformanceDAO perfDAO = new PerformanceDAO();

    public void goToDashboard() {
        AdminDashboardView dashboardView = new AdminDashboardView(this);
        LoginView.primaryStage.setScene(dashboardView.getScene());
        loadDashboardStats(dashboardView);
    }

    public void loadDashboardStats(AdminDashboardView dashboardView) {
        try {
            int playerCount      = playerDAO.getAllPlayers().size();
            int matchCount       = matchDAO.getAllMatches().size();
            int performanceCount = perfDAO.getTotalCount();

            dashboardView.updateStats(playerCount, matchCount, performanceCount);

        } catch (Exception error) {
            // dashboard stays at "—" if Firestore load fails
        }
    }

    public void goToPlayers() {
        Runnable backToDashboard = new Runnable() {
            @Override
            public void run() {
                goToDashboard();
            }
        };
        LoginView.primaryStage.setScene(new PlayerManagementView(this).getScene(backToDashboard));
    }

    public void goToMatches() {
        Runnable backToDashboard = new Runnable() {
            @Override
            public void run() {
                goToDashboard();
            }
        };
        LoginView.primaryStage.setScene(new MatchManagementView(new MatchController()).getScene(backToDashboard));
    }

    public void logout() {
        new AuthDAO().logout();
        LoginView.primaryStage.setScene(LoginView.loginScene);
    }

    // Simple methods — views call these directly and show errors themselves

    public List<Player> getAllPlayers() throws Exception {
        return playerDAO.getAllPlayers();
    }

    public List<Player> searchPlayers(String query) throws Exception {
        return playerDAO.searchPlayers(query);
    }

    public void addPlayer(Player player) throws Exception {
        playerDAO.addPlayer(player);
    }

    public void editPlayer(Player player) throws Exception {
        playerDAO.updatePlayer(player);
    }

    public void deletePlayer(String playerId) throws Exception {
        playerDAO.deletePlayer(playerId);
    }
}
