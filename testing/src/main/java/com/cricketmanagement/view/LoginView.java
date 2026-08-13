package com.cricketmanagement.view;

import com.cricketmanagement.controller.LoginController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class LoginView extends Application {

    // Shared stage — all controllers use LoginView.primaryStage.setScene(...) to navigate
    public static Stage primaryStage;

    // The login scene stored once at startup so any controller can come back to it
    public static Scene loginScene;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        LoginController controller = new LoginController();
        loginScene = buildScene(controller);

        primaryStage.setTitle("Cricket Player Management System");
        primaryStage.setWidth(1100);
        primaryStage.setHeight(700);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    private Scene buildScene(LoginController controller) {
        VBox root = new VBox(28);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f0f4f8;");

        Label title = new Label("Cricket Player Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label subtitle = new Label("Sign in to continue");
        subtitle.setFont(Font.font(15));
        subtitle.setStyle("-fx-text-fill: #6b7280;");

        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(400);
        card.setPadding(new Insets(36));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 16, 0, 0, 4);");

        Label emailLbl = fieldLabel("Email");
        TextField emailField = styledField("Enter your email");

        Label passLbl = fieldLabel("Password");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter your password");
        passField.setPrefHeight(42);
        passField.setStyle(fieldStyle());

        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 13;");
        errorLbl.setWrapText(true);

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(44);
        loginBtn.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white;"
                + "-fx-font-size: 15; -fx-background-radius: 8; -fx-cursor: hand;");

        Hyperlink signupLink = new Hyperlink("Don't have an account? Sign up");
        signupLink.setStyle("-fx-font-size: 13;");

        loginBtn.setOnAction(e ->
            controller.handleLogin(emailField.getText(), passField.getText(), errorLbl)
        );
        signupLink.setOnAction(e -> controller.goToSignup());

        card.getChildren().addAll(emailLbl, emailField, passLbl, passField,
                errorLbl, loginBtn, signupLink);

        root.getChildren().addAll(title, subtitle, card);
        return new Scene(root);
    }

    private Label fieldLabel(String text) {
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

    private String fieldStyle() {
        return "-fx-background-radius: 6; -fx-border-color: #d1d5db;"
                + "-fx-border-radius: 6; -fx-font-size: 14; -fx-padding: 0 12;";
    }
}
