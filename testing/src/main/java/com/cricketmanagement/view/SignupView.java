package com.cricketmanagement.view;

import com.cricketmanagement.controller.SignupController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

public class SignupView {

    private final SignupController controller;

    public SignupView(SignupController controller) {
        this.controller = controller;
    }

    public Scene getScene(Runnable back) {
        VBox root = new VBox(24);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f0f4f8;");

        Label title = new Label("Create Account");
        title.setFont(Font.font("System", FontWeight.BOLD, 26));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(420);
        card.setPadding(new Insets(32));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 16, 0, 0, 4);");

        TextField nameField    = styledField("Full Name");
        TextField emailField   = styledField("Email");
        PasswordField passField   = styledPass("Password");
        PasswordField confirmField = styledPass("Confirm Password");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("PLAYER", "ADMIN");
        roleBox.setValue("PLAYER");
        roleBox.setPrefWidth(Double.MAX_VALUE);
        roleBox.setPrefHeight(42);

        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 13;");
        errorLbl.setWrapText(true);

        Button signupBtn = new Button("Create Account");
        signupBtn.setMaxWidth(Double.MAX_VALUE);
        signupBtn.setPrefHeight(44);
        signupBtn.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white;"
                + "-fx-font-size: 15; -fx-background-radius: 8; -fx-cursor: hand;");

        Hyperlink loginLink = new Hyperlink("Already have an account? Login");

        signupBtn.setOnAction(e -> controller.handleSignup(
                nameField.getText(), emailField.getText(),
                passField.getText(), confirmField.getText(),
                roleBox.getValue(), errorLbl));
        loginLink.setOnAction(e -> controller.goToLogin());

        card.getChildren().addAll(
                label("Full Name"), nameField,
                label("Email"), emailField,
                label("Password"), passField,
                label("Confirm Password"), confirmField,
                label("Role"), roleBox,
                errorLbl, signupBtn, loginLink);

        HBox backRow = new HBox();
        backRow.setMaxWidth(420);
        Button backBtn = new Button("← Back to Login");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #1d4ed8;"
                + "-fx-cursor: hand; -fx-font-size: 13;");
        backBtn.setOnAction(e -> back.run());
        backRow.getChildren().add(backBtn);

        root.getChildren().addAll(backRow, title, card);
        return new Scene(root);
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 13; -fx-text-fill: #374151; -fx-font-weight: bold;");
        return l;
    }

    private TextField styledField(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setPrefHeight(42);
        f.setStyle(fieldStyle());
        return f;
    }

    private PasswordField styledPass(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        f.setPrefHeight(42);
        f.setStyle(fieldStyle());
        return f;
    }

    private String fieldStyle() {
        return "-fx-background-radius: 6; -fx-border-color: #d1d5db;"
                + "-fx-border-radius: 6; -fx-font-size: 14; -fx-padding: 0 12;";
    }
}
