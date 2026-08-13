package com.cricketmanagement.view;

import com.cricketmanagement.controller.PlayerController;
import com.cricketmanagement.dao.AuthDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerDashboardView {

    private final PlayerController controller;

    // Stat label references so the controller can push live data in
    private Label matchesVal, runsVal, wicketsVal, avgVal, srVal;

    public PlayerDashboardView(PlayerController controller) {
        this.controller = controller;
    }

    /** Called by PlayerController after Firestore data loads. Must be on FX thread. */
    public void updateStats(int matches, int runs, int wickets, double avg, double sr) {
        if (matchesVal != null) matchesVal.setText(String.valueOf(matches));
        if (runsVal    != null) runsVal.setText(String.valueOf(runs));
        if (wicketsVal != null) wicketsVal.setText(String.valueOf(wickets));
        if (avgVal     != null) avgVal.setText(String.format("%.2f", avg));
        if (srVal      != null) srVal.setText(String.format("%.2f", sr));
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildMain());
        return new Scene(root);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.setPadding(new Insets(24, 14, 24, 14));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #1a1a2e;");

        Label appName = new Label("CricketMS");
        appName.setFont(Font.font("System", FontWeight.BOLD, 18));
        appName.setStyle("-fx-text-fill: #60a5fa;");
        VBox.setMargin(appName, new Insets(0, 0, 16, 0));

        String name = AuthDAO.getCurrentUser() != null
                ? AuthDAO.getCurrentUser().getName() : "Player";
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 13;");
        VBox.setMargin(nameLabel, new Insets(0, 0, 24, 0));

        Button dashBtn     = navBtn("Dashboard", true);
        Button profileBtn  = navBtn("Profile", false);
        Button matchesBtn  = navBtn("Matches", false);
        Button analyticsBtn = navBtn("Analytics", false);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setPrefHeight(38);
        logoutBtn.setStyle("-fx-background-color: #991b1b; -fx-text-fill: white;"
                + "-fx-background-radius: 6; -fx-cursor: hand;");

        profileBtn.setOnAction(e -> controller.goToProfile());
        matchesBtn.setOnAction(e -> controller.goToMatches());
        analyticsBtn.setOnAction(e -> controller.goToAnalytics());
        logoutBtn.setOnAction(e -> controller.logout());

        sidebar.getChildren().addAll(appName, nameLabel,
                dashBtn, profileBtn, matchesBtn, analyticsBtn, spacer, logoutBtn);
        return sidebar;
    }

    private VBox buildMain() {
        VBox main = new VBox(28);
        main.setPadding(new Insets(36));
        main.setStyle("-fx-background-color: #f0f4f8;");

        String name = AuthDAO.getCurrentUser() != null
                ? AuthDAO.getCurrentUser().getName() : "Player";
        Label welcome = new Label("Welcome, " + name + "!");
        welcome.setFont(Font.font("System", FontWeight.BOLD, 24));

        Label sub = new Label("Here is your performance overview");
        sub.setStyle("-fx-text-fill: #6b7280;");

        matchesVal = statVal("–");
        runsVal    = statVal("–");
        wicketsVal = statVal("–");
        avgVal     = statVal("–");
        srVal      = statVal("–");

        HBox statsRow = new HBox(16);
        statsRow.getChildren().addAll(
                statCard("Matches",     matchesVal, "#3b82f6"),
                statCard("Runs",        runsVal,    "#10b981"),
                statCard("Wickets",     wicketsVal, "#8b5cf6"),
                statCard("Average",     avgVal,     "#f59e0b"),
                statCard("Strike Rate", srVal,      "#ef4444")
        );

        Label hint = new Label("Navigate using the sidebar to view your profile, matches, and analytics.");
        hint.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 13;");

        main.getChildren().addAll(welcome, sub, statsRow, hint);
        return main;
    }

    private Label statVal(String initial) {
        Label l = new Label(initial);
        l.setFont(Font.font("System", FontWeight.BOLD, 30));
        return l;
    }

    private VBox statCard(String label, Label valLabel, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(160);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");

        valLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 30;");

        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13;");

        card.getChildren().addAll(valLabel, lbl);
        return card;
    }

    private Button navBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(40);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(active
                ? "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-size: 14; -fx-cursor: hand;"
                : "-fx-background-color: transparent; -fx-text-fill: #d1d5db; -fx-background-radius: 6; -fx-font-size: 14; -fx-cursor: hand;");
        return btn;
    }
}
