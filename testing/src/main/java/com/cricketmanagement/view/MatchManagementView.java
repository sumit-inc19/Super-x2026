package com.cricketmanagement.view;

import com.cricketmanagement.controller.AdminController;
import com.cricketmanagement.controller.MatchController;
import com.cricketmanagement.model.Match;
import com.cricketmanagement.util.Validator;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MatchManagementView {

    private final MatchController matchController;
    private TableView<Match> table;
    private Label statusLabel;

    public MatchManagementView(MatchController matchController) {
        this.matchController = matchController;
    }

    public Scene getScene(Runnable back) {
        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildContent(back));
        loadMatches();
        return new Scene(root);
    }

    private VBox buildSidebar() {
        AdminController adminController = new AdminController();
        AdminDashboardView adminDashboard = new AdminDashboardView(adminController);
        VBox sidebar = adminDashboard.buildSidebar();

        // Highlight the "Matches" button as active (amber colour)
        for (Node node : sidebar.getChildren()) {
            if (node instanceof Button) {
                Button button = (Button) node;
                if (button.getText().equals("Matches")) {
                    button.setStyle("-fx-background-color: #d97706; -fx-text-fill: white;"
                            + "-fx-background-radius: 6; -fx-font-size: 14; -fx-cursor: hand;");
                }
            }
        }
        return sidebar;
    }

    private VBox buildContent(Runnable back) {
        VBox content = new VBox(16);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f0f4f8;");

        Button backBtn = new Button("← Back to Dashboard");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1d4ed8;"
                + "-fx-cursor: hand; -fx-font-size: 13;");
        backBtn.setOnAction(e -> back.run());

        Label title = new Label("Match Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Button addBtn = new Button("+ Add Match");
        addBtn.setPrefHeight(38);
        addBtn.setStyle("-fx-background-color: #059669; -fx-text-fill: white;"
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        addBtn.setOnAction(e -> showMatchDialog(null));

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13;");

        HBox toolbar = new HBox(addBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(backBtn, title, toolbar, statusLabel, table);
        return content;
    }

    private TableView<Match> buildTable() {
        TableView<Match> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Match, String> idCol = new TableColumn<>("Match ID");
        idCol.setCellValueFactory(data -> {
            String value = data.getValue().getMatchId();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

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

        TableColumn<Match, String> tourCol = new TableColumn<>("Tournament");
        tourCol.setCellValueFactory(data -> {
            String value = data.getValue().getTournament();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Match, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(160);
        actionCol.setCellFactory(column -> new TableCell<Match, Void>() {
            Button editBtn   = actionBtn("Edit",   "#1d4ed8");
            Button deleteBtn = actionBtn("Delete", "#dc2626");
            HBox buttonBox   = new HBox(8, editBtn, deleteBtn);

            // This block runs once when the cell is created — sets up button actions
            {
                editBtn.setOnAction(e -> {
                    Match selected = getTableView().getItems().get(getIndex());
                    showMatchDialog(selected);
                });
                deleteBtn.setOnAction(e -> {
                    Match selected = getTableView().getItems().get(getIndex());
                    confirmDelete(selected);
                });
            }

            @Override
            protected void updateItem(Void value, boolean isEmpty) {
                super.updateItem(value, isEmpty);
                if (isEmpty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonBox);
                }
            }
        });

        table.getColumns().addAll(idCol, team1Col, team2Col, dateCol, venueCol, statusCol, tourCol, actionCol);
        return table;
    }

    private void loadMatches() {
        try {
            List<Match> matches = matchController.getAllMatches();
            table.getItems().setAll(matches);
            statusLabel.setText(matches.size() + " matches");
        } catch (Exception error) {
            statusLabel.setText("Error: " + error.getMessage());
        }
    }

    private void confirmDelete(Match match) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete match: " + match.getTeam1() + " vs " + match.getTeam2() + "?");

        Optional<ButtonType> result = confirmDialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                matchController.deleteMatch(match.getMatchId());
                loadMatches();
            } catch (Exception error) {
                new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
            }
        }
    }

    private void showMatchDialog(Match existing) {
        boolean isNewMatch = (existing == null);
        Match match = isNewMatch ? new Match() : existing;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isNewMatch ? "Add Match" : "Edit Match");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField team1Field  = dialogField(match.getTeam1());
        TextField team2Field  = dialogField(match.getTeam2());
        TextField dateField   = dialogField(match.getDate());
        dateField.setPromptText("YYYY-MM-DD");
        TextField timeField   = dialogField(match.getTime());
        TextField venueField  = dialogField(match.getVenue());
        TextField tourField   = dialogField(match.getTournament());

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Upcoming", "Live", "Completed", "Cancelled");
        if (match.getStatus() != null) {
            statusBox.setValue(match.getStatus());
        } else {
            statusBox.setValue("Upcoming");
        }

        // Error label shown inside the dialog when validation fails
        Label dialogError = new Label();
        dialogError.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12;");
        dialogError.setWrapText(true);

        addDialogRow(grid, 0, "Team 1 *",   team1Field);
        addDialogRow(grid, 1, "Team 2 *",   team2Field);
        addDialogRow(grid, 2, "Date *",      dateField);
        addDialogRow(grid, 3, "Time",        timeField);
        addDialogRow(grid, 4, "Venue",       venueField);
        grid.add(new Label("Status"),        0, 5);
        grid.add(statusBox,                  1, 5);
        addDialogRow(grid, 6, "Tournament",  tourField);
        grid.add(dialogError,                0, 7, 2, 1);  // spans both columns

        dialog.getDialogPane().setContent(grid);

        // Intercept the OK button click — validate before allowing the dialog to close
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String team1  = team1Field.getText().trim();
            String team2  = team2Field.getText().trim();
            String date   = dateField.getText().trim();
            String time   = timeField.getText().trim();
            String venue  = venueField.getText().trim();
            String tour   = tourField.getText().trim();

            if (!Validator.isValidTeamName(team1)) {
                dialogError.setText("Team 1 must be 2–50 letters, numbers, and spaces. Example: India");
                event.consume();
                return;
            }
            if (!Validator.isValidTeamName(team2)) {
                dialogError.setText("Team 2 must be 2–50 letters, numbers, and spaces. Example: Australia");
                event.consume();
                return;
            }
            if (!Validator.isValidDate(date)) {
                dialogError.setText("Date must be in YYYY-MM-DD format. Example: 2024-06-15");
                event.consume();
                return;
            }
            if (!time.isEmpty() && !Validator.isValidTime(time)) {
                dialogError.setText("Time must be in HH:MM format (24-hour). Example: 14:30");
                event.consume();
                return;
            }
            if (!venue.isEmpty() && !Validator.isValidVenue(venue)) {
                dialogError.setText("Venue must contain only letters, numbers, spaces, commas, and dots.");
                event.consume();
                return;
            }
            if (!tour.isEmpty() && !Validator.isValidTeamName(tour)) {
                dialogError.setText("Tournament name must contain only letters, numbers, and spaces.");
                event.consume();
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            if (isNewMatch) {
                match.setMatchId(UUID.randomUUID().toString());
            }
            match.setTeam1(team1Field.getText().trim());
            match.setTeam2(team2Field.getText().trim());
            match.setDate(dateField.getText().trim());
            match.setTime(timeField.getText().trim());
            match.setVenue(venueField.getText().trim());
            match.setStatus(statusBox.getValue());
            match.setTournament(tourField.getText().trim());

            try {
                if (isNewMatch) {
                    matchController.addMatch(match);
                } else {
                    matchController.updateMatch(match);
                }
                loadMatches();
            } catch (Exception error) {
                new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
            }
        }
    }

    private TextField dialogField(String value) {
        TextField field = new TextField(value != null ? value : "");
        field.setPrefWidth(240);
        return field;
    }

    private void addDialogRow(GridPane grid, int row, String labelText, TextField field) {
        grid.add(new Label(labelText), 0, row);
        grid.add(field, 1, row);
    }

    private Button actionBtn(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-background-radius: 4; -fx-font-size: 12; -fx-cursor: hand;");
        return button;
    }
}
