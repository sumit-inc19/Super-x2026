package com.cricketmanagement.dao;

import com.cricketmanagement.model.Player;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class PlayerDAO {

    Firestore db= FirestoreClient.getFirestore();

    public void addPlayer(Player player) throws ExecutionException, InterruptedException {
        db.collection("players").document(player.getPlayerId()).set(toMap(player)).get();
    }

    public Player getPlayer(String playerId) throws ExecutionException, InterruptedException {
        DocumentSnapshot doc = db.collection("players").document(playerId).get().get();
        return doc.exists() ? fromDocument(doc) : null;
    }

    public void updatePlayer(Player player) throws ExecutionException, InterruptedException {
        db.collection("players").document(player.getPlayerId()).set(toMap(player)).get();
    }

    public void deletePlayer(String playerId) throws ExecutionException, InterruptedException {
        db.collection("players").document(playerId).delete().get();
    }

    public List<Player> getAllPlayers() throws ExecutionException, InterruptedException {
        QuerySnapshot snapshot = db.collection("players").get().get();
        List<Player> players = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            players.add(fromDocument(doc));
        }
        return players;
    }

    public List<Player> searchPlayers(String query) throws ExecutionException, InterruptedException {
        String queryLower = query.toLowerCase();
        List<Player> all = getAllPlayers();
        List<Player> results = new ArrayList<>();
        for (Player p : all) {
            if (p.getName() != null && p.getName().toLowerCase().contains(queryLower)) {
                results.add(p);
            }
        }
        return results;
    }

    private Map<String, Object> toMap(Player p) {
        Map<String, Object> m = new HashMap<>();
        m.put("playerId",     p.getPlayerId());
        m.put("name",         p.getName());
        m.put("email",        p.getEmail());
        m.put("mobile",       p.getMobile());
        m.put("dateOfBirth",  p.getDateOfBirth());
        m.put("gender",       p.getGender());
        m.put("city",         p.getCity());
        m.put("team",         p.getTeam());
        m.put("playingRole",  p.getPlayingRole());
        m.put("battingStyle", p.getBattingStyle());
        m.put("bowlingStyle", p.getBowlingStyle());
        m.put("jerseyNumber",     p.getJerseyNumber());
        m.put("profileImageUrl",  p.getProfileImageUrl());
        return m;
    }

    private Player fromDocument(DocumentSnapshot doc) {
        Player p = new Player();
        p.setPlayerId(doc.getString("playerId"));
        p.setName(doc.getString("name"));
        p.setEmail(doc.getString("email"));
        p.setMobile(doc.getString("mobile"));
        p.setDateOfBirth(doc.getString("dateOfBirth"));
        p.setGender(doc.getString("gender"));
        p.setCity(doc.getString("city"));
        p.setTeam(doc.getString("team"));
        p.setPlayingRole(doc.getString("playingRole"));
        p.setBattingStyle(doc.getString("battingStyle"));
        p.setBowlingStyle(doc.getString("bowlingStyle"));
        p.setJerseyNumber(doc.getString("jerseyNumber"));
        p.setProfileImageUrl(doc.getString("profileImageUrl"));
        return p;
    }
}
