package com.cricketmanagement.view;

import com.cricketmanagement.controller.AdminController;
import com.cricketmanagement.dao.AuthDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminDashboardView {

    private final AdminController controller;

    private Label playersVal, matchesVal, perfsVal;

    public AdminDashboardView(AdminController controller) {
        this.controller = controller;
    }

    public void updateStats(int players, int matches, int performances) {
        if (playersVal  != null) playersVal.setText(String.valueOf(players));
        if (matchesVal  != null) matchesVal.setText(String.valueOf(matches));
        if (perfsVal    != null) perfsVal.setText(String.valueOf(performances));
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildMain());
        return new Scene(root);
    }

    VBox buildSidebar() {
        VBox sidebar = new VBox(6);
        sidebar.setPadding(new Insets(24, 14, 24, 14));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #111827;");

        Label appName = new Label("CricketMS Admin");
        appName.setFont(Font.font("System", FontWeight.BOLD, 16));
        appName.setStyle("-fx-text-fill: #f59e0b;");
        VBox.setMargin(appName, new Insets(0, 0, 20, 0));

        String name = AuthDAO.getCurrentUser() != null
                ? AuthDAO.getCurrentUser().getName() : "Admin";
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 13;");
        VBox.setMargin(nameLabel, new Insets(0, 0, 24, 0));

        Button dashBtn    = navBtn("Dashboard", true);
        Button playersBtn = navBtn("Players",   false);
        Button matchesBtn = navBtn("Matches",   false);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setPrefHeight(38);
        logoutBtn.setStyle("-fx-background-color: #991b1b; -fx-text-fill: white;"
                + "-fx-background-radius: 6; -fx-cursor: hand;");

        playersBtn.setOnAction(e -> controller.goToPlayers());
        matchesBtn.setOnAction(e -> controller.goToMatches());
        logoutBtn.setOnAction(e -> controller.logout());

        sidebar.getChildren().addAll(appName, nameLabel,
                dashBtn, playersBtn, matchesBtn, spacer, logoutBtn);
        return sidebar;
    }

    private VBox buildMain() {
        VBox main = new VBox(28);
        main.setPadding(new Insets(36));
        main.setStyle("-fx-background-color: #f0f4f8;");

        Label welcome = new Label("Admin Dashboard");
        welcome.setFont(Font.font("System", FontWeight.BOLD, 24));

        Label sub = new Label("System overview");
        sub.setStyle("-fx-text-fill: #6b7280;");

        playersVal = cardVal("—");
        matchesVal = cardVal("—");
        perfsVal   = cardVal("—");

        HBox statsRow = new HBox(20);
        statsRow.getChildren().addAll(
                adminCard("Total Players",      playersVal,  "#3b82f6", e -> controller.goToPlayers()),
                adminCard("Total Matches",      matchesVal,  "#10b981", e -> controller.goToMatches()),
                adminCard("Total Performances", perfsVal,    "#8b5cf6", e -> {})
        );

        main.getChildren().addAll(welcome, sub, statsRow);
        return main;
    }

    private Label cardVal(String initial) {
        Label l = new Label(initial);
        l.setFont(Font.font("System", FontWeight.BOLD, 32));
        return l;
    }

    private VBox adminCard(String label, Label valLabel, String color,
            javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(24));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");

        valLabel.setStyle("-fx-text-fill: " + color + ";");

        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13;");

        Button viewBtn = new Button("View");
        viewBtn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 12;");
        viewBtn.setOnAction(action);

        card.getChildren().addAll(valLabel, lbl, viewBtn);
        return card;
    }

    Button navBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(40);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(active
                ? "-fx-background-color: #d97706; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-size: 14; -fx-cursor: hand;"
                : "-fx-background-color: transparent; -fx-text-fill: #d1d5db; -fx-background-radius: 6; -fx-font-size: 14; -fx-cursor: hand;");
        return btn;
    }
}
