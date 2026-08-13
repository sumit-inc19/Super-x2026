package com.cricketmanagement.view;

import com.cricketmanagement.controller.PlayerAnalyticsController;
import com.cricketmanagement.model.MatchParticipation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.*;

import java.util.List;

public class PlayerAnalyticsView {

    private final PlayerAnalyticsController controller;

    private Label matchesVal, runsVal, avgVal, srVal, wicketsVal, highestVal;
    private BarChart<String, Number> runsChart;
    private BarChart<String, Number> wicketsChart;

    public PlayerAnalyticsView(PlayerAnalyticsController controller) {
        this.controller = controller;
    }

    public Scene getScene(Runnable back) {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f4f8;");
        root.getChildren().addAll(buildTopBar(back), buildContent());
        return new Scene(root);
    }

    private HBox buildTopBar(Runnable back) {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 24, 16, 24));
        bar.setStyle("-fx-background-color: white; -fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");

        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1d4ed8;"
                + "-fx-cursor: hand; -fx-font-size: 14;");
        backBtn.setOnAction(e -> back.run());

        Label title = new Label("Analytics");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        bar.getChildren().addAll(backBtn, title);
        return bar;
    }

    private ScrollPane buildContent() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(28));

        // Stat cards
        HBox statsRow = new HBox(16);
        matchesVal = statVal("0");
        runsVal    = statVal("0");
        avgVal     = statVal("0.00");
        srVal      = statVal("0.00");
        wicketsVal = statVal("0");
        highestVal = statVal("0");

        statsRow.getChildren().addAll(
                statCard("Matches",     matchesVal, "#3b82f6"),
                statCard("Total Runs",  runsVal,    "#10b981"),
                statCard("Average",     avgVal,     "#f59e0b"),
                statCard("Strike Rate", srVal,      "#8b5cf6"),
                statCard("Wickets",     wicketsVal, "#ef4444"),
                statCard("Highest",     highestVal, "#06b6d4")
        );

        // Charts
        runsChart    = buildBarChart("Runs per Match", "Match #", "Runs");
        wicketsChart = buildBarChart("Wickets per Match", "Match #", "Wickets");

        HBox charts = new HBox(20, runsChart, wicketsChart);
        HBox.setHgrow(runsChart, Priority.ALWAYS);
        HBox.setHgrow(wicketsChart, Priority.ALWAYS);

        Label loading = new Label("Loading analytics…");
        loading.setStyle("-fx-text-fill: #6b7280;");

        content.getChildren().addAll(statsRow, charts, loading);

        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);
        return sp;
    }

    public void updateStats(int matches, int runs, double avg, double sr, int wickets, int highest) {
        matchesVal.setText(String.valueOf(matches));
        runsVal.setText(String.valueOf(runs));
        avgVal.setText(String.format("%.2f", avg));
        srVal.setText(String.format("%.2f", sr));
        wicketsVal.setText(String.valueOf(wickets));
        highestVal.setText(String.valueOf(highest));
    }

    public void updateChart(List<MatchParticipation> performances) {
        XYChart.Series<String, Number> runsSeries    = new XYChart.Series<>();
        XYChart.Series<String, Number> wicketsSeries = new XYChart.Series<>();
        runsSeries.setName("Runs");
        wicketsSeries.setName("Wickets");

        for (int i = 0; i < performances.size(); i++) {
            String label = "M" + (i + 1);
            runsSeries.getData().add(new XYChart.Data<>(label, performances.get(i).getRuns()));
            wicketsSeries.getData().add(new XYChart.Data<>(label, performances.get(i).getWickets()));
        }

        runsChart.getData().setAll(runsSeries);
        wicketsChart.getData().setAll(wicketsSeries);
    }

    private VBox statCard(String label, Label valLabel, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(150);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        valLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 28;");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12;");
        card.getChildren().addAll(valLabel, lbl);
        return card;
    }

    private Label statVal(String initial) {
        Label l = new Label(initial);
        l.setFont(Font.font("System", FontWeight.BOLD, 28));
        return l;
    }

    private BarChart<String, Number> buildBarChart(String title, String xLabel, String yLabel) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setPrefHeight(260);
        return chart;
    }
}
