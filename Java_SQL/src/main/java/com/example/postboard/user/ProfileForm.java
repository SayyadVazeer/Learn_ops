package com.example.postboard.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** The profile page: everything optional, filled in after signing up. */
public class ProfileForm {

    @Email(message = "That does not look like an email address.")
    @Size(max = 120, message = "Emails can be at most 120 characters.")
    private String email;

    @Size(max = 20, message = "That gender value is too long.")
    private String gender;

    @Size(max = 500, message = "Keep the bio under 500 characters.")
    private String bio;

    @Size(max = 80, message = "Locations can be at most 80 characters.")
    private String location;

    public static ProfileForm from(AppUser user) {
        ProfileForm form = new ProfileForm();
        form.setEmail(user.getEmail());
        form.setGender(user.getGender());
        form.setBio(user.getBio());
        form.setLocation(user.getLocation());
        return form;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
