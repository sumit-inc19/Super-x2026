package com.cricketmanagement.view;

import com.cricketmanagement.controller.MatchController;
import com.cricketmanagement.model.Match;
import com.cricketmanagement.model.MatchParticipation;
import com.cricketmanagement.util.Validator;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

import java.util.List;
import java.util.Optional;

public class PlayerMatchesView {

    private final MatchController controller;
    private TableView<Match> historyTable;
    private TableView<Match> liveTable;
    private Label statusLabel;

    public PlayerMatchesView(MatchController controller) {
        this.controller = controller;
    }

    public Scene getScene(Runnable back) {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f4f8;");

        root.getChildren().addAll(buildTopBar(back), buildContent());
        loadData();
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

        Label title = new Label("Matches");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(backBtn, title, spacer, statusLabel);
        return bar;
    }

    private TabPane buildContent() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        tabs.getTabs().addAll(buildHistoryTab(), buildLiveTab());
        return tabs;
    }

    private Tab buildHistoryTab() {
        historyTable = buildMatchTable();

        // Extra column: Add Performance button
        TableColumn<Match, Void> actionCol = new TableColumn<>("Performance");
        actionCol.setPrefWidth(140);
        actionCol.setCellFactory(column -> new TableCell<Match, Void>() {
            Button addBtn = new Button("Add Performance");

            // This block runs once when the cell is created — sets up the button
            {
                addBtn.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white;"
                        + "-fx-background-radius: 4; -fx-font-size: 12; -fx-cursor: hand;");
                addBtn.setOnAction(e -> {
                    Match selectedMatch = getTableView().getItems().get(getIndex());
                    showPerformanceDialog(selectedMatch);
                });
            }

            @Override
            protected void updateItem(Void value, boolean isEmpty) {
                super.updateItem(value, isEmpty);
                if (isEmpty) {
                    setGraphic(null);
                } else {
                    setGraphic(addBtn);
                }
            }
        });

        historyTable.getColumns().add(actionCol);

        VBox box = new VBox(historyTable);
        box.setPadding(new Insets(16));
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        return new Tab("My Match History", box);
    }

    private Tab buildLiveTab() {
        liveTable = buildMatchTable();

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white;"
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> loadLiveMatches());

        VBox box = new VBox(12, refreshBtn, liveTable);
        box.setPadding(new Insets(16));
        VBox.setVgrow(liveTable, Priority.ALWAYS);

        return new Tab("Live / Upcoming (API)", box);
    }

    private TableView<Match> buildMatchTable() {
        TableView<Match> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Match, String> team1Col = new TableColumn<>("Team 1");
        team1Col.setCellValueFactory(data -> {
            String value = data.getValue().getTeam1();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Match, String> team2Col = new TableColumn<>("Team 2");
        team2Col.setCellValueFactory(data -> {
            String value = data.getValue().getTeam2();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Match, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> {
            String value = data.getValue().getDate();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Match, String> venueCol = new TableColumn<>("Venue");
        venueCol.setCellValueFactory(data -> {
            String value = data.getValue().getVenue();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Match, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> {
            String value = data.getValue().getStatus();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        table.getColumns().addAll(team1Col, team2Col, dateCol, venueCol, statusCol);
        return table;
    }

    private void loadData() {
        loadAllMatches();
        loadLiveMatches();
    }

    private void loadAllMatches() {
        try {
            List<Match> matches = controller.getAllMatches();
            historyTable.getItems().setAll(matches);
        } catch (Exception error) {
            statusLabel.setText("History error: " + error.getMessage());
        }
    }

    private void loadLiveMatches() {
        try {
            List<Match> matches = controller.getCurrentMatches();
            liveTable.getItems().setAll(matches);
            statusLabel.setText("");
        } catch (Exception error) {
            statusLabel.setText("API error: " + error.getMessage());
        }
    }

    private void showPerformanceDialog(Match match) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Performance — " + match.getTeam1() + " vs " + match.getTeam2());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField runsField         = numberField();
        TextField ballsFacedField   = numberField();
        TextField foursField        = numberField();
        TextField sixesField        = numberField();
        TextField wicketsField      = numberField();
        TextField oversBowledField  = numberField();
        TextField runsConcededField = numberField();
        TextField catchesField      = numberField();

        // Error label shown inside the dialog when validation fails
        Label dialogError = new Label();
        dialogError.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12;");
        dialogError.setWrapText(true);

        addRow(grid, 0, "Runs",          runsField);
        addRow(grid, 1, "Balls Faced",   ballsFacedField);
        addRow(grid, 2, "Fours",         foursField);
        addRow(grid, 3, "Sixes",         sixesField);
        addRow(grid, 4, "Wickets",       wicketsField);
        addRow(grid, 5, "Overs Bowled",  oversBowledField);
        addRow(grid, 6, "Runs Conceded", runsConcededField);
        addRow(grid, 7, "Catches",       catchesField);
        grid.add(dialogError,            0, 8, 2, 1);  // spans both columns

        dialog.getDialogPane().setContent(grid);

        // Intercept the OK button click — validate before allowing the dialog to close
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            // All stat fields must be whole numbers (digits only, no minus sign)
            if (!Validator.isValidStat(runsField.getText().trim())) {
                dialogError.setText("Runs must be a whole number. Example: 75");
                event.consume(); return;
            }
            if (!Validator.isValidStat(ballsFacedField.getText().trim())) {
                dialogError.setText("Balls Faced must be a whole number. Example: 60");
                event.consume(); return;
            }
            if (!Validator.isValidStat(foursField.getText().trim())) {
                dialogError.setText("Fours must be a whole number. Example: 8");
                event.consume(); return;
            }
            if (!Validator.isValidStat(sixesField.getText().trim())) {
                dialogError.setText("Sixes must be a whole number. Example: 3");
                event.consume(); return;
            }
            if (!Validator.isValidStat(wicketsField.getText().trim())) {
                dialogError.setText("Wickets must be a whole number. Example: 2");
                event.consume(); return;
            }
            if (!Validator.isValidOvers(oversBowledField.getText().trim())) {
                dialogError.setText("Overs must be a whole number or X.Y where Y is 0–5. Example: 4 or 3.2");
                event.consume(); return;
            }
            if (!Validator.isValidStat(runsConcededField.getText().trim())) {
                dialogError.setText("Runs Conceded must be a whole number. Example: 30");
                event.consume(); return;
            }
            if (!Validator.isValidStat(catchesField.getText().trim())) {
                dialogError.setText("Catches must be a whole number. Example: 1");
                event.consume();
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            MatchParticipation perf = new MatchParticipation();
            perf.setMatchId(match.getMatchId());
            perf.setRuns(readInt(runsField));
            perf.setBallsFaced(readInt(ballsFacedField));
            perf.setFours(readInt(foursField));
            perf.setSixes(readInt(sixesField));
            perf.setWickets(readInt(wicketsField));
            perf.setOvers(readDouble(oversBowledField));
            perf.setRunsConceded(readInt(runsConcededField));
            perf.setCatches(readInt(catchesField));

            try {
                controller.addPerformance(perf);
                new Alert(Alert.AlertType.INFORMATION, "Performance added.").showAndWait();
            } catch (Exception error) {
                new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
            }
        }
    }

    private void addRow(GridPane grid, int row, String labelText, TextField field) {
        grid.add(new Label(labelText), 0, row);
        grid.add(field, 1, row);
    }

    private TextField numberField() {
        TextField field = new TextField("0");
        field.setPrefWidth(100);
        return field;
    }

    private int readInt(TextField field) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double readDouble(TextField field) {
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
