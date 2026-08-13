package com.cricketmanagement.view;

import com.cricketmanagement.controller.PlayerProfileController;
import com.cricketmanagement.model.Player;
import com.cricketmanagement.util.Validator;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import javafx.stage.FileChooser;

import java.io.File;

public class PlayerProfileView {

    private final PlayerProfileController controller;
    private Player player;

    // Text form fields
    private TextField nameField, mobileField, dobField, cityField, teamField, jerseyField;
    private ComboBox<String> genderBox, roleBox, battingBox, bowlingBox;

    // Avatar section widgets — updated when a new photo is uploaded
    private ImageView avatarImageView;
    private Label avatarInitialsLabel;
    private Label uploadStatusLabel;

    public PlayerProfileView(PlayerProfileController controller, Player player) {
        this.controller = controller;
        this.player = player != null ? player : new Player();
    }

    public Scene getScene(Runnable back) {
        BorderPane root = new BorderPane();
        root.setTop(buildTopBar(back));

        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: #f0f4f8;");
        root.setCenter(scroll);
        return new Scene(root);
    }

    private HBox buildTopBar(Runnable back) {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 24, 16, 24));
        bar.setStyle("-fx-background-color: white; -fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");

        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1d4ed8; -fx-cursor: hand;");
        backBtn.setOnAction(e -> back.run());

        Label title = new Label("My Profile");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));

        bar.getChildren().addAll(backBtn, title);
        return bar;
    }

    private VBox buildContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(28));

        content.getChildren().addAll(
                buildAvatarCard(),
                sectionCard("Personal Information", buildPersonalGrid()),
                sectionCard("Cricket Information", buildCricketGrid()),
                buildSaveButton()
        );
        return content;
    }

    // -----------------------------------------------------------------------
    // Profile picture card
    // -----------------------------------------------------------------------

    private HBox buildAvatarCard() {
        // Blue circle background
        Circle bgCircle = new Circle(45);
        bgCircle.setFill(Color.web("#1d4ed8"));

        // Initials shown when no photo has been uploaded yet
        avatarInitialsLabel = new Label(getInitials(player.getName()));
        avatarInitialsLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        avatarInitialsLabel.setStyle("-fx-text-fill: white;");

        // The actual photo — hidden until a URL is available
        avatarImageView = new ImageView();
        avatarImageView.setFitWidth(90);
        avatarImageView.setFitHeight(90);
        avatarImageView.setPreserveRatio(false);
        avatarImageView.setVisible(false);

        // Clip the image into a circle shape
        Circle imageClip = new Circle(45, 45, 45);
        avatarImageView.setClip(imageClip);

        // Stack everything into a 90×90 circle avatar
        StackPane avatar = new StackPane(bgCircle, avatarInitialsLabel, avatarImageView);
        avatar.setPrefSize(90, 90);
        avatar.setMaxSize(90, 90);

        // If the player already has a photo stored, load it now
        if (player.getProfileImageUrl() != null && !player.getProfileImageUrl().isEmpty()) {
            showImage(player.getProfileImageUrl());
        }

        // Status label shows "Uploading…" / "Done" feedback
        uploadStatusLabel = new Label();
        uploadStatusLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12;");

        Button changePhotoBtn = new Button("Change Photo");
        changePhotoBtn.setStyle("-fx-background-color: #e5e7eb; -fx-text-fill: #111827;"
                + "-fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 14 6 14;");
        changePhotoBtn.setOnAction(e -> openImageChooser());

        Label playerNameLabel = new Label(player.getName() != null ? player.getName() : "Player");
        playerNameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        VBox info = new VBox(8, playerNameLabel, changePhotoBtn, uploadStatusLabel);
        info.setAlignment(Pos.CENTER_LEFT);

        HBox card = new HBox(20, avatar, info);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(22));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);");
        return card;
    }

    private void openImageChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Photo");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.jpeg", "*.png")
        );

        File selectedFile = fileChooser.showOpenDialog(LoginView.primaryStage);

        if (selectedFile != null) {
            uploadStatusLabel.setText("Uploading…");

            controller.uploadProfileImage(selectedFile, player, () -> {
                showImage(player.getProfileImageUrl());
                uploadStatusLabel.setText("Photo updated!");
            });
        }
    }

    // Loads the image from a URL and swaps out the initials placeholder
    private void showImage(String url) {
        // Image(url, true) fetches the image in the background automatically
        Image img = new Image(url, true);
        avatarImageView.setImage(img);
        avatarImageView.setVisible(true);
        avatarInitialsLabel.setVisible(false);
    }

    // Returns up to two capital letters from the player's name
    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] words = name.trim().split(" ");
        if (words.length == 1) return words[0].substring(0, 1).toUpperCase();
        return (words[0].substring(0, 1) + words[words.length - 1].substring(0, 1)).toUpperCase();
    }

    // -----------------------------------------------------------------------
    // Form sections
    // -----------------------------------------------------------------------

    private VBox sectionCard(String title, GridPane grid) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(22));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);");

        Label sectionTitle = new Label(title);
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 15));

        card.getChildren().addAll(sectionTitle, grid);
        return card;
    }

    private GridPane buildPersonalGrid() {
        nameField   = field(player.getName());
        mobileField = field(player.getMobile());
        dobField    = field(player.getDateOfBirth());
        dobField.setPromptText("YYYY-MM-DD");
        cityField   = field(player.getCity());
        genderBox   = combo("Male", "Female", "Other");
        if (player.getGender() != null) genderBox.setValue(player.getGender());

        GridPane g = grid();
        addRow(g,   0, "Full Name",     nameField);
        addRow(g,   1, "Mobile",        mobileField);
        addRow(g,   2, "Date of Birth", dobField);
        addRow(g,   3, "City",          cityField);
        addCombo(g, 4, "Gender",        genderBox);
        return g;
    }

    private GridPane buildCricketGrid() {
        teamField   = field(player.getTeam());
        jerseyField = field(player.getJerseyNumber());
        roleBox     = combo("Batsman", "Bowler", "All-Rounder", "Wicket-Keeper");
        battingBox  = combo("Right-handed", "Left-handed");
        bowlingBox  = combo("Right-arm fast", "Right-arm spin", "Left-arm fast", "Left-arm spin", "N/A");
        if (player.getPlayingRole()  != null) roleBox.setValue(player.getPlayingRole());
        if (player.getBattingStyle() != null) battingBox.setValue(player.getBattingStyle());
        if (player.getBowlingStyle() != null) bowlingBox.setValue(player.getBowlingStyle());

        GridPane g = grid();
        addRow(g,   0, "Team",          teamField);
        addRow(g,   1, "Jersey No.",    jerseyField);
        addCombo(g, 2, "Playing Role",  roleBox);
        addCombo(g, 3, "Batting Style", battingBox);
        addCombo(g, 4, "Bowling Style", bowlingBox);
        return g;
    }

    private HBox buildSaveButton() {
        Button saveBtn = new Button("Save Profile");
        saveBtn.setPrefHeight(44);
        saveBtn.setPadding(new Insets(0, 32, 0, 32));
        saveBtn.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white;"
                + "-fx-font-size: 14; -fx-background-radius: 8; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> {
            String name    = nameField.getText().trim();
            String mobile  = mobileField.getText().trim();
            String dob     = dobField.getText().trim();
            String city    = cityField.getText().trim();
            String team    = teamField.getText().trim();
            String jersey  = jerseyField.getText().trim();

            // Required field
            if (!Validator.isValidName(name)) {
                new Alert(Alert.AlertType.ERROR,
                        "Name must contain only letters and spaces (2–50 characters).\n"
                        + "Example: Rohit Sharma").showAndWait();
                return;
            }
            // Optional fields — only validate if the user typed something
            if (!mobile.isEmpty() && !Validator.isValidMobile(mobile)) {
                new Alert(Alert.AlertType.ERROR,
                        "Mobile number must be exactly 10 digits.\n"
                        + "Example: 9876543210").showAndWait();
                return;
            }
            if (!dob.isEmpty() && !Validator.isValidDate(dob)) {
                new Alert(Alert.AlertType.ERROR,
                        "Date of birth must be in YYYY-MM-DD format.\n"
                        + "Example: 2000-06-15").showAndWait();
                return;
            }
            if (!city.isEmpty() && !Validator.isValidCity(city)) {
                new Alert(Alert.AlertType.ERROR,
                        "City must contain only letters and spaces (2–50 characters).\n"
                        + "Example: Mumbai").showAndWait();
                return;
            }
            if (!team.isEmpty() && !Validator.isValidTeamName(team)) {
                new Alert(Alert.AlertType.ERROR,
                        "Team name must contain only letters, numbers, and spaces.\n"
                        + "Example: Mumbai Indians").showAndWait();
                return;
            }
            if (!jersey.isEmpty() && !Validator.isValidJerseyNumber(jersey)) {
                new Alert(Alert.AlertType.ERROR,
                        "Jersey number must be 1 to 3 digits.\n"
                        + "Example: 7 or 99").showAndWait();
                return;
            }

            player.setName(name);
            player.setMobile(mobile);
            player.setDateOfBirth(dob);
            player.setCity(city);
            player.setGender(genderBox.getValue());
            player.setTeam(team);
            player.setJerseyNumber(jersey);
            player.setPlayingRole(roleBox.getValue());
            player.setBattingStyle(battingBox.getValue());
            player.setBowlingStyle(bowlingBox.getValue());
            controller.saveProfile(player);
        });
        HBox row = new HBox(saveBtn);
        row.setPadding(new Insets(4, 0, 8, 0));
        return row;
    }

    // -----------------------------------------------------------------------
    // Small helpers
    // -----------------------------------------------------------------------

    private GridPane grid() {
        GridPane g = new GridPane();
        g.setHgap(20);
        g.setVgap(12);
        ColumnConstraints c1 = new ColumnConstraints(140);
        ColumnConstraints c2 = new ColumnConstraints(300);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

    private void addRow(GridPane g, int row, String lbl, TextField f) {
        g.add(label(lbl), 0, row);
        g.add(f, 1, row);
    }

    private void addCombo(GridPane g, int row, String lbl, ComboBox<String> cb) {
        g.add(label(lbl), 0, row);
        g.add(cb, 1, row);
    }

    private TextField field(String value) {
        TextField f = new TextField(value != null ? value : "");
        f.setPrefHeight(38);
        f.setStyle("-fx-background-radius: 6; -fx-border-color: #d1d5db; -fx-border-radius: 6; -fx-padding: 0 10;");
        return f;
    }

    private ComboBox<String> combo(String... items) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        cb.setPrefWidth(300);
        cb.setPrefHeight(38);
        return cb;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #374151; -fx-font-size: 13;");
        return l;
    }
}
