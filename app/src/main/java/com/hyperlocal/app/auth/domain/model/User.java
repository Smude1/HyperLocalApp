package com.hyperlocal.app.auth.domain.model;

/**
 * Domain-level representation of the authenticated user. Kept separate from
 * the network DTO (see auth.data.remote) so that backend field-name changes
 * don't ripple into ViewModels/UI — only the mapper in the repository needs
 * to change.
 */
public class User {

    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final UserRole role;
    private final String profileImageUrl;
    private final float rating;

    public User(String id, String name, String email, String phone, UserRole role,
                String profileImageUrl, float rating) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.profileImageUrl = profileImageUrl;
        this.rating = rating;
    }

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

    public UserRole getRole() {
        return role;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public float getRating() {
        return rating;
    }
}
