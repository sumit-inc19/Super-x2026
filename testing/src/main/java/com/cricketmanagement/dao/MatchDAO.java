package com.cricketmanagement.dao;

import com.cricketmanagement.model.Match;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class MatchDAO {

    private Firestore db=FirestoreClient.getFirestore();

    public void addMatch(Match match) throws ExecutionException, InterruptedException {
        db.collection("matches").document(match.getMatchId()).set(toMap(match)).get();
    }

    public Match getMatch(String matchId) throws ExecutionException, InterruptedException {
        DocumentSnapshot doc = db.collection("matches").document(matchId).get().get();
        return doc.exists() ? fromDocument(doc) : null;
    }

    public void updateMatch(Match match) throws ExecutionException, InterruptedException {
        db.collection("matches").document(match.getMatchId()).set(toMap(match)).get();
    }

    public void deleteMatch(String matchId) throws ExecutionException, InterruptedException {
        db.collection("matches").document(matchId).delete().get();
    }

    public List<Match> getAllMatches() throws ExecutionException, InterruptedException {
        QuerySnapshot snapshot = db.collection("matches").get().get();
        List<Match> matches = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            matches.add(fromDocument(doc));
        }
        return matches;
    }

    private Map<String, Object> toMap(Match m) {
        Map<String, Object> map = new HashMap<>();
        map.put("matchId",    m.getMatchId());
        map.put("team1",      m.getTeam1());
        map.put("team2",      m.getTeam2());
        map.put("date",       m.getDate());
        map.put("time",       m.getTime());
        map.put("venue",      m.getVenue());
        map.put("status",     m.getStatus());
        map.put("tournament", m.getTournament());
        return map;
    }

    private Match fromDocument(DocumentSnapshot doc) {
        Match m = new Match();
        m.setMatchId(doc.getString("matchId"));
        m.setTeam1(doc.getString("team1"));
        m.setTeam2(doc.getString("team2"));
        m.setDate(doc.getString("date"));
        m.setTime(doc.getString("time"));
        m.setVenue(doc.getString("venue"));
        m.setStatus(doc.getString("status"));
        m.setTournament(doc.getString("tournament"));
        return m;
    }
}
