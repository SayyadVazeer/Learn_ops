package com.example.postboard.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class AccountService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public boolean usernameTaken(String username) {
        return username != null && users.existsByUsernameIgnoreCase(username.trim());
    }

    @Transactional(readOnly = true)
    public boolean emailTakenByOther(String email, Long userId) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return users.findByEmailIgnoreCase(email.trim())
                .filter(other -> !other.getId().equals(userId))
                .isPresent();
    }

    /** Hashes the password with BCrypt and stores the account. */
    @Transactional
    public AppUser register(SignupForm form) {
        AppUser user = new AppUser();
        user.setUsername(form.getUsername().trim());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole("ROLE_USER");
        return users.save(user);
    }

    /**
     * "Continue as guest": a real account with a random password nobody knows,
     * so each visitor gets their own posts and cannot log back into it later.
     */
    @Transactional
    public AppUser createGuest() {
        AppUser guest = new AppUser();
        guest.setUsername("guest" + UUID.randomUUID().toString().replace("-", "").substring(0, 6));
        guest.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
        guest.setRole("ROLE_USER");
        guest.setGuest(true);
        return users.save(guest);
    }

    @Transactional
    public AppUser updateProfile(AppUser user, ProfileForm form) {
        AppUser managed = users.findById(user.getId())
                .orElseThrow(() -> new IllegalStateException("Account disappeared"));

        managed.setEmail(blankToNull(form.getEmail(), true));
        managed.setGender(blankToNull(form.getGender(), false));
        managed.setBio(blankToNull(form.getBio(), false));
        managed.setLocation(blankToNull(form.getLocation(), false));
        return managed;
    }

    private static String blankToNull(String value, boolean lowercase) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return lowercase ? trimmed.toLowerCase(Locale.ROOT) : trimmed;
    }
}
