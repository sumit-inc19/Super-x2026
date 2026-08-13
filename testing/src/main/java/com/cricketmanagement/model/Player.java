package com.cricketmanagement.model;

public class Player {

    // Personal information
    private String playerId;
    private String name;
    private String email;
    private String mobile;
    private String dateOfBirth;
    private String gender;
    private String city;

    // Cricket information
    private String team;
    private String playingRole;
    private String battingStyle;
    private String bowlingStyle;
    private String jerseyNumber;

    // Profile photo stored in Cloudinary; URL saved to Firestore
    private String profileImageUrl;

    public Player() {}

    public Player(String playerId, String name, String email) {
        this.playerId = playerId;
        this.name = name;
        this.email = email;
    }

    public String getPlayerId()   { return playerId; }
    public void setPlayerId(String playerId) { this.playerId = playerId; }

    public String getName()       { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail()      { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobile()     { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender()     { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getCity()       { return city; }
    public void setCity(String city) { this.city = city; }

    public String getTeam()       { return team; }
    public void setTeam(String team) { this.team = team; }

    public String getPlayingRole() { return playingRole; }
    public void setPlayingRole(String playingRole) { this.playingRole = playingRole; }

    public String getBattingStyle() { return battingStyle; }
    public void setBattingStyle(String battingStyle) { this.battingStyle = battingStyle; }

    public String getBowlingStyle() { return bowlingStyle; }
    public void setBowlingStyle(String bowlingStyle) { this.bowlingStyle = bowlingStyle; }

    public String getJerseyNumber() { return jerseyNumber; }
    public void setJerseyNumber(String jerseyNumber) { this.jerseyNumber = jerseyNumber; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
}
