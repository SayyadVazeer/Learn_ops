package com.example.postboard.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * What the signup page sends: only a username and a password. Everything else
 * (email, gender, bio, location) is optional and lives on the profile page.
 * Rules follow the original app: username 6-32 characters, password 8+.
 */
public class SignupForm {

    @NotBlank(message = "Choose a username.")
    @Size(min = 6, max = 32, message = "Usernames are between 6 and 32 characters.")
    @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Use letters, numbers, dots, dashes or underscores only.")
    private String username;

    @NotBlank(message = "Choose a password.")
    @Size(min = 8, max = 72, message = "Passwords are between 8 and 72 characters.")
    private String password;

    @NotBlank(message = "Repeat your password.")
    private String passwordConfirm;

    /** BCrypt only looks at the first 72 bytes, so we never accept more. */
    public boolean passwordsMatch() {
        return password != null && password.equals(passwordConfirm);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    public void setPasswordConfirm(String passwordConfirm) {
        this.passwordConfirm = passwordConfirm;
    }
}
