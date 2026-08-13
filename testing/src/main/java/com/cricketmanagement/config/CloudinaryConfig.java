package com.cricketmanagement.config;

import com.cloudinary.Cloudinary;

import java.util.HashMap;
import java.util.Map;

public class CloudinaryConfig {

    private static Cloudinary cloudinary;

    // Runs automatically when the class is first loaded — same pattern as FirebaseConfig
    static {
        initialize();
    }

    public static void initialize() {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "eg1emi5z");
        config.put("api_key",    "319995472245157");
        config.put("api_secret", "nu0WQrXZxjiG56nkKm2CkezP8q8");
        cloudinary = new Cloudinary(config);
        System.out.println("Cloudinary initialized.");
    }

    public static Cloudinary getCloudinary() {
        return cloudinary;
    }
}
