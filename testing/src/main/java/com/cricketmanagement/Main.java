package com.cricketmanagement;

import com.cricketmanagement.view.LoginView;
import javafx.application.Application;

public class Main {

    public static void main(String[] args) {
        try {
            Class.forName("com.cricketmanagement.config.FirebaseConfig");
            Class.forName("com.cricketmanagement.config.CloudinaryConfig");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Application.launch(LoginView.class,args);
    }
}
