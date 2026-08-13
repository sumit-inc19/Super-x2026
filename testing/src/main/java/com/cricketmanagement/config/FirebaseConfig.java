package com.cricketmanagement.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseConfig {

    static {
        initialize();
    }

    public static void initialize() {
        try {
            FileInputStream serviceAccount = new FileInputStream("testing/src/main/resources/java2026.json");
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            System.out.println("Firebase initialized.");
        } catch (IOException e) {
            System.err.println("Firebase initialization failed: " + e.getMessage());
            System.err.println("Place firebase-service-account.json in the project root.");
        }
    }

}
