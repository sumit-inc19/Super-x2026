package com.cricketmanagement.dao;

import com.cricketmanagement.config.CricketApiConfig;
import com.cricketmanagement.model.Match;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class CricketApiDAO {

    private final HttpClient client = HttpClient.newHttpClient();

    public List<Match> getCurrentMatches() throws Exception {
        return fetchFromApi(CricketApiConfig.CURRENT_MATCHES);
    }

    public List<Match> getUpcomingMatches() throws Exception {
        return fetchFromApi(CricketApiConfig.UPCOMING_MATCHES);
    }

    private List<Match> fetchFromApi(String apiUrl) throws Exception {
        List<Match> matches = new ArrayList<>();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            return matches;
        }

        // CricAPI returns { "data": [ {...}, {...} ] }
        JSONObject root = new JSONObject(response.body());
        if (!root.has("data")) {
            return matches;
        }

        JSONArray data = root.getJSONArray("data");

        for (int i = 0; i < data.length(); i++) {
            JSONObject obj = data.getJSONObject(i);

            Match m = new Match();
            m.setMatchId(getString(obj, "id"));

            // Teams are returned as an array: ["Team A", "Team B"]
            if (obj.has("teams")) {
                JSONArray teams = obj.getJSONArray("teams");
                m.setTeam1(teams.length() > 0 ? teams.getString(0) : "");
                m.setTeam2(teams.length() > 1 ? teams.getString(1) : "");
            } else {
                m.setTeam1(getString(obj, "name"));
            }

            m.setDate(getString(obj, "date"));
            m.setVenue(getString(obj, "venue"));
            m.setStatus(getString(obj, "status"));
            m.setTournament(getString(obj, "series_id"));
            matches.add(m);
        }

        return matches;
    }

    // Returns the value for key as a String, or empty string if missing or null
    private String getString(JSONObject obj, String key) {
        if (obj.has(key) && !obj.isNull(key)) {
            return obj.getString(key);
        }
        return "";
    }
}
