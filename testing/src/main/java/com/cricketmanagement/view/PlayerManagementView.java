package com.cricketmanagement.view;

import com.cricketmanagement.controller.AdminController;
import com.cricketmanagement.model.Player;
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

public class PlayerManagementView {

    private final AdminController controller;
    private TableView<Player> table;
    private TextField searchField;
    private Label statusLabel;

    public PlayerManagementView(AdminController controller) {
        this.controller = controller;
    }

    public Scene getScene(Runnable back) {
        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildContent(back));
        loadPlayers();
        return new Scene(root);
    }

    private VBox buildSidebar() {
        AdminDashboardView adminDashboard = new AdminDashboardView(controller);
        VBox sidebar = adminDashboard.buildSidebar();

        // Highlight the "Players" button as active (amber colour)
        for (Node node : sidebar.getChildren()) {
            if (node instanceof Button) {
                Button button = (Button) node;
                if (button.getText().equals("Players")) {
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

        Label title = new Label("Player Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        searchField = new TextField();
        searchField.setPromptText("Search by name…");
        searchField.setPrefWidth(280);
        searchField.setPrefHeight(38);
        searchField.setStyle("-fx-background-radius: 6; -fx-border-color: #d1d5db; -fx-border-radius: 6;");

        Button searchBtn = toolBtn("Search",       "#1d4ed8");
        Button addBtn    = toolBtn("+ Add Player", "#059669");
        searchBtn.setOnAction(e -> searchPlayers());
        addBtn.setOnAction(e -> showPlayerDialog(null));

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13;");

        HBox toolbar = new HBox(10, searchField, searchBtn, addBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(backBtn, title, toolbar, statusLabel, table);
        return content;
    }

    private TableView<Player> buildTable() {
        TableView<Player> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Player, String> idCol = new TableColumn<>("Player ID");
        idCol.setCellValueFactory(data -> {
            String value = data.getValue().getPlayerId();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Player, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> {
            String value = data.getValue().getName();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Player, String> teamCol = new TableColumn<>("Team");
        teamCol.setCellValueFactory(data -> {
            String value = data.getValue().getTeam();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Player, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(data -> {
            String value = data.getValue().getPlayingRole();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Player, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> {
            String value = data.getValue().getEmail();
            if (value == null) value = "";
            return new SimpleStringProperty(value);
        });

        TableColumn<Player, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(160);
        actionCol.setCellFactory(column -> new TableCell<Player, Void>() {
            Button editBtn   = actionBtn("Edit",   "#1d4ed8");
            Button deleteBtn = actionBtn("Delete", "#dc2626");
            HBox buttonBox   = new HBox(8, editBtn, deleteBtn);

            // This block runs once when the cell is created — sets up button actions
            {
                editBtn.setOnAction(e -> {
                    Player selected = getTableView().getItems().get(getIndex());
                    showPlayerDialog(selected);
                });
                deleteBtn.setOnAction(e -> {
                    Player selected = getTableView().getItems().get(getIndex());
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

        table.getColumns().addAll(idCol, nameCol, teamCol, roleCol, emailCol, actionCol);
        return table;
    }

    private void loadPlayers() {
        try {
            List<Player> players = controller.getAllPlayers();
            table.getItems().setAll(players);
            statusLabel.setText(players.size() + " players");
        } catch (Exception error) {
            statusLabel.setText("Error: " + error.getMessage());
        }
    }

    private void searchPlayers() {
        String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            loadPlayers();
            return;
        }

        try {
            List<Player> players = controller.searchPlayers(searchText);
            table.getItems().setAll(players);
        } catch (Exception error) {
            statusLabel.setText("Error: " + error.getMessage());
        }
    }

    private void confirmDelete(Player player) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete player \"" + player.getName() + "\"?");

        Optional<ButtonType> result = confirmDialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                controller.deletePlayer(player.getPlayerId());
                loadPlayers();
            } catch (Exception error) {
                new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
            }
        }
    }

    private void showPlayerDialog(Player existing) {
        boolean isNewPlayer = (existing == null);
        Player player = isNewPlayer ? new Player() : existing;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isNewPlayer ? "Add Player" : "Edit Player");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField nameField   = dialogField(player.getName());
        TextField emailField  = dialogField(player.getEmail());
        TextField teamField   = dialogField(player.getTeam());
        TextField roleField   = dialogField(player.getPlayingRole());
        TextField cityField   = dialogField(player.getCity());
        TextField jerseyField = dialogField(player.getJerseyNumber());

        // Error label shown inside the dialog when validation fails
        Label dialogError = new Label();
        dialogError.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12;");
        dialogError.setWrapText(true);

        addDialogRow(grid, 0, "Name *",       nameField);
        addDialogRow(grid, 1, "Email *",      emailField);
        addDialogRow(grid, 2, "Team",         teamField);
        addDialogRow(grid, 3, "Playing Role", roleField);
        addDialogRow(grid, 4, "City",         cityField);
        addDialogRow(grid, 5, "Jersey No.",   jerseyField);
        grid.add(dialogError,                 0, 6, 2, 1);  // spans both columns

        dialog.getDialogPane().setContent(grid);

        // Intercept the OK button click — validate before allowing the dialog to close
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String name   = nameField.getText().trim();
            String email  = emailField.getText().trim();
            String jersey = jerseyField.getText().trim();
            String city   = cityField.getText().trim();
            String team   = teamField.getText().trim();

            if (!Validator.isValidName(name)) {
                dialogError.setText("Name must contain only letters and spaces (2–50 characters). Example: Rohit Sharma");
                event.consume();  // keeps the dialog open
                return;
            }
            if (!Validator.isValidEmail(email)) {
                dialogError.setText("Invalid email. Example: player@cricket.com");
                event.consume();
                return;
            }
            if (!jersey.isEmpty() && !Validator.isValidJerseyNumber(jersey)) {
                dialogError.setText("Jersey number must be 1–3 digits. Example: 7 or 99");
                event.consume();
                return;
            }
            if (!city.isEmpty() && !Validator.isValidCity(city)) {
                dialogError.setText("City must contain only letters and spaces. Example: Mumbai");
                event.consume();
                return;
            }
            if (!team.isEmpty() && !Validator.isValidTeamName(team)) {
                dialogError.setText("Team name must contain only letters, numbers, and spaces. Example: Mumbai Indians");
                event.consume();
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            if (isNewPlayer) {
                player.setPlayerId(UUID.randomUUID().toString());
            }
            player.setName(nameField.getText().trim());
            player.setEmail(emailField.getText().trim());
            player.setTeam(teamField.getText().trim());
            player.setPlayingRole(roleField.getText().trim());
            player.setCity(cityField.getText().trim());
            player.setJerseyNumber(jerseyField.getText().trim());

            try {
                if (isNewPlayer) {
                    controller.addPlayer(player);
                } else {
                    controller.editPlayer(player);
                }
                loadPlayers();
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

    private Button toolBtn(String text, String color) {
        Button button = new Button(text);
        button.setPrefHeight(38);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        return button;
    }

    private Button actionBtn(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white;"
                + "-fx-background-radius: 4; -fx-font-size: 12; -fx-cursor: hand;");
        return button;
    }
}
