package com.cricketmanagement.controller;

import com.cricketmanagement.dao.CloudinaryDAO;
import com.cricketmanagement.dao.PlayerDAO;
import com.cricketmanagement.model.Player;
import javafx.scene.control.Alert;

import java.io.File;

public class PlayerProfileController {

    private final PlayerDAO playerDAO = new PlayerDAO();
    private Player player;

    public PlayerProfileController(Player player) {
        this.player = player;
    }

    public void saveProfile(Player updatedPlayer) {
        try {
            playerDAO.updatePlayer(updatedPlayer);
            new Alert(Alert.AlertType.INFORMATION, "Profile saved successfully.").showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Save failed: " + e.getMessage()).showAndWait();
        }
    }

    public void uploadProfileImage(File imageFile, Player currentPlayer, Runnable onSuccess) {
        try {
            CloudinaryDAO cloudinaryDAO = new CloudinaryDAO();
            String imageUrl = cloudinaryDAO.uploadImage(imageFile, currentPlayer.getPlayerId());

            currentPlayer.setProfileImageUrl(imageUrl);
            playerDAO.updatePlayer(currentPlayer);

            onSuccess.run();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Upload failed: " + e.getMessage()).showAndWait();
        }
    }
}
