package com.cricketmanagement.dao;

import com.cricketmanagement.model.User;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthDAO {

    private static final String WEB_API_KEY = "AIzaSyCQ_ARQo3aBAh1Lzr77jycqYhN5vT3I8JY";

    private static final String SIGNUP_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + WEB_API_KEY;

    private static final String SIGNIN_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + WEB_API_KEY;

    private final HttpClient client = HttpClient.newHttpClient();
    private final UserDAO userDAO   = new UserDAO();

    private static User currentUser;

    public User signup(String name, String email, String password, String role) throws Exception {
        JSONObject json = postJson(SIGNUP_URL, buildAuthBody(email, password));
        String uid = json.getString("localId");
        User user = new User(uid, name, email, role);
        userDAO.createUser(user);
        currentUser = user;
        return user;
    }

    public User login(String email, String password) throws Exception {
        JSONObject json = postJson(SIGNIN_URL, buildAuthBody(email, password));
        String uid = json.getString("localId");
        User user = userDAO.getUserById(uid);
        if (user == null) {
            throw new Exception("User profile not found. Please sign up first.");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    // Sends a POST request with a JSON body and returns the parsed response
    private JSONObject postJson(String apiUrl, String body) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONObject json = new JSONObject(response.body());

        // Firebase puts the error message inside json → "error" → "message"
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorMessage = "Authentication failed";
            if (json.has("error")) {
                errorMessage = json.getJSONObject("error").getString("message");
            }
            throw new Exception(errorMessage);
        }

        return json;
    }

    // Builds the JSON string that Firebase auth expects
    private String buildAuthBody(String email, String password) {
        return "{\"email\":\"" + email
                + "\",\"password\":\"" + password
                + "\",\"returnSecureToken\":true}";
    }
}
