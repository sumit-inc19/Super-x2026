package com.cricketmanagement.dao;

import com.cricketmanagement.config.CloudinaryConfig;
import com.cloudinary.utils.ObjectUtils;

import java.io.File;
import java.util.Map;

public class CloudinaryDAO {

    // Uploads the image file to Cloudinary and returns the public HTTPS URL.
    // Using the player's ID as public_id means re-uploading overwrites the old
    // photo instead of creating a new file every time.
    public String uploadImage(File imageFile, String publicId) throws Exception {
        Map result = CloudinaryConfig.getCloudinary().uploader().upload(
                imageFile,
                ObjectUtils.asMap(
                        "public_id", publicId,
                        "folder",    "cricket_profiles"
                )
        );
        return (String) result.get("secure_url");
    }
}
