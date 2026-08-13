package com.cricketmanagement.config;

public interface CricketApiConfig {

    public static final String API_KEY = "f7e880c4-2360-4598-9eb1-9e1464c50459";
    public static final String BASE_URL = "https://api.cricapi.com/v1";

    public static final String CURRENT_MATCHES = BASE_URL + "/currentMatches?apikey=" + API_KEY + "&offset=0";
    public static final String UPCOMING_MATCHES = BASE_URL + "/matches?apikey=" + API_KEY + "&offset=0";
    public static final String MATCH_INFO      = BASE_URL + "/match_info?apikey=" + API_KEY + "&id=";
}
