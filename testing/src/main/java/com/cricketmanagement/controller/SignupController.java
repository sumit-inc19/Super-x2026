package com.cricketmanagement.controller;

import com.cricketmanagement.dao.AuthDAO;
import com.cricketmanagement.util.Validator;
import com.cricketmanagement.view.LoginView;
import javafx.scene.control.Label;

public class SignupController {

    private final AuthDAO authDAO = new AuthDAO();

    public void handleSignup(String name, String email, String password,
                             String confirm, String role, Label errorLabel) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            errorLabel.setText("All fields are required.");
            return;
        }
        if (!Validator.isValidName(name)) {
            errorLabel.setText("Name must contain only letters and spaces (2–50 characters).");
            return;
        }
        if (!Validator.isValidEmail(email)) {
            errorLabel.setText("Invalid email. Example: player@cricket.com");
            return;
        }
        if (!Validator.isValidPassword(password)) {
            errorLabel.setText("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }
        try {
            authDAO.signup(name, email, password, role);
            LoginView.primaryStage.setScene(LoginView.loginScene);
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    public void goToLogin() {
        LoginView.primaryStage.setScene(LoginView.loginScene);
    }
}
