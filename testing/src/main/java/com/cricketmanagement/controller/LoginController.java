package com.cricketmanagement.controller;

import com.cricketmanagement.dao.AuthDAO;
import com.cricketmanagement.model.User;
import com.cricketmanagement.util.Validator;
import com.cricketmanagement.view.LoginView;
import com.cricketmanagement.view.SignupView;
import javafx.scene.control.Label;

public class LoginController {

    private final AuthDAO authDAO = new AuthDAO();

    public void handleLogin(String email, String password, Label errorLabel) {
        if (email.isBlank() || password.isBlank()) {
            errorLabel.setText("Please enter email and password.");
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
        try {
            User user = authDAO.login(email, password);
            if (user.isAdmin()) {
                new AdminController().goToDashboard();
            } else {
                new PlayerController().goToDashboard();
            }
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    public void goToSignup() {
        Runnable backToLogin = new Runnable() {
            @Override
            public void run() {
                LoginView.primaryStage.setScene(LoginView.loginScene);
            }
        };

        LoginView.primaryStage.setScene(
                new SignupView(new SignupController()).getScene(backToLogin)
        );
    }
}
