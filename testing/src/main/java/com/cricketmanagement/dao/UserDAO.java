package com.cricketmanagement.dao;

import com.cricketmanagement.model.User;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class UserDAO {

    Firestore db= FirestoreClient.getFirestore();

    // private Firestore db() { 
    //     return FirestoreClient.getFirestore();
    // }

    public void createUser(User user) throws ExecutionException, InterruptedException {
        Map<String, Object> data = new HashMap<>();
        data.put("name",  user.getName());
        data.put("email", user.getEmail());
        data.put("role",  user.getRole());
        db.collection("users").document(user.getUid()).set(data).get();
    }

    public User getUserById(String uid) throws ExecutionException, InterruptedException {
        DocumentSnapshot doc = db.collection("users").document(uid).get().get();
        if (!doc.exists()) return null;
        User user = new User();
        user.setUid(uid);
        user.setName(doc.getString("name"));
        user.setEmail(doc.getString("email"));
        user.setRole(doc.getString("role"));
        return user;
    }
}
