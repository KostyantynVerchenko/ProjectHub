package com.example.projecthub.user.api.request;

import com.example.projecthub.user.domain.User;
import jakarta.validation.constraints.NotBlank;

public class UserSelfUpdateRequest {
    @NotBlank
    private String displayName;
    private String firstName;
    private String lastName;
    private String bio;

    public UserSelfUpdateRequest() {}

    public UserSelfUpdateRequest(User user) {
        this.displayName = user.getDisplayName();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.bio = user.getBio();
    }

    public @NotBlank String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(@NotBlank String displayName) {
        this.displayName = displayName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
