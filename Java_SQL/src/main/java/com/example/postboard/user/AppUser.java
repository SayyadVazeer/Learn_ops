package com.example.postboard.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An account. The table is created by Flyway (V3 + V4); only the password hash
 * is stored, never the password itself. Email and the profile fields are
 * optional - you fill them in on the profile page, not at signup.
 */
@Entity
@Table(name = "users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String username;

    @Column(length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** Single role for now: ROLE_USER, the same one the original app used. */
    @Column(nullable = false, length = 20)
    private String role = "ROLE_USER";

    @Column(length = 20)
    private String gender;

    @Column(length = 500)
    private String bio;

    @Column(length = 80)
    private String location;

    /** Throwaway account created by "continue as guest". */
    @Column(nullable = false)
    private boolean guest;

    /** What other people see: "Guest" for guests, otherwise the username. */
    public String getDisplayName() {
        return guest ? "Guest" : username;
    }

    /** "sayyad.vazeer" -> "SV", shown in the header next to the name. */
    public String getInitials() {
        String source = getDisplayName();
        if (source == null || source.isBlank()) {
            return "?";
        }
        String[] parts = source.trim().split("[\\s._-]+");
        StringBuilder initials = new StringBuilder();
        for (int i = 0; i < Math.min(parts.length, 2); i++) {
            initials.append(Character.toUpperCase(parts[i].charAt(0)));
        }
        return initials.toString();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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

    public boolean isGuest() {
        return guest;
    }

    public void setGuest(boolean guest) {
        this.guest = guest;
    }
}
