package com.cricketmanagement.dao;

import com.cricketmanagement.model.MatchParticipation;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class PerformanceDAO {

    private Firestore db() { return FirestoreClient.getFirestore(); }

    public void addPerformance(MatchParticipation p) throws ExecutionException, InterruptedException {
        db().collection("performances").document(p.getPerformanceId()).set(toMap(p)).get();
    }

    public List<MatchParticipation> getPlayerPerformances(String playerId)
            throws ExecutionException, InterruptedException {
        QuerySnapshot snapshot = db().collection("performances")
                .whereEqualTo("playerId", playerId).get().get();
        return toPerfList(snapshot);
    }

    public List<MatchParticipation> getMatchPerformances(String matchId)
            throws ExecutionException, InterruptedException {
        QuerySnapshot snapshot = db().collection("performances")
                .whereEqualTo("matchId", matchId).get().get();
        return toPerfList(snapshot);
    }

    public int getTotalCount() throws ExecutionException, InterruptedException {
        return (int) db().collection("performances").get().get().size();
    }

    private List<MatchParticipation> toPerfList(QuerySnapshot snapshot) {
        List<MatchParticipation> list = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    private Map<String, Object> toMap(MatchParticipation p) {
        Map<String, Object> m = new HashMap<>();
        m.put("performanceId", p.getPerformanceId());
        m.put("playerId",      p.getPlayerId());
        m.put("matchId",       p.getMatchId());
        m.put("runs",          p.getRuns());
        m.put("ballsFaced",    p.getBallsFaced());
        m.put("fours",         p.getFours());
        m.put("sixes",         p.getSixes());
        m.put("wickets",       p.getWickets());
        m.put("overs",         p.getOvers());
        m.put("runsConceded",  p.getRunsConceded());
        m.put("catches",       p.getCatches());
        return m;
    }

    private MatchParticipation fromDocument(DocumentSnapshot doc) {
        MatchParticipation p = new MatchParticipation();
        p.setPerformanceId(doc.getString("performanceId"));
        p.setPlayerId(doc.getString("playerId"));
        p.setMatchId(doc.getString("matchId"));
        p.setRuns(intVal(doc, "runs"));
        p.setBallsFaced(intVal(doc, "ballsFaced"));
        p.setFours(intVal(doc, "fours"));
        p.setSixes(intVal(doc, "sixes"));
        p.setWickets(intVal(doc, "wickets"));
        p.setOvers(dblVal(doc, "overs"));
        p.setRunsConceded(intVal(doc, "runsConceded"));
        p.setCatches(intVal(doc, "catches"));
        return p;
    }

    private int intVal(DocumentSnapshot doc, String field) {
        Long v = doc.getLong(field);
        return v != null ? v.intValue() : 0;
    }

    private double dblVal(DocumentSnapshot doc, String field) {
        Double v = doc.getDouble(field);
        return v != null ? v : 0.0;
    }
}
