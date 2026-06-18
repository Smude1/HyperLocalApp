package com.hyperlocal.app.auth.data.remote.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Wire-format representation of a user, as embedded inside AuthResponse.
 * Field names here must match the backend contract exactly; this is the
 * ONLY place that needs to change if the backend renames a field.
 */
public class UserDto {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("role")
    private String role;

    @SerializedName("profileImageUrl")
    private String profileImageUrl;

    @SerializedName("rating")
    private float rating;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public float getRating() {
        return rating;
    }
}
