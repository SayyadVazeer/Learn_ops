package com.example.postboard.security;

import com.example.postboard.user.AppUser;
import com.example.postboard.user.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Turns "who is logged in" into the account row. Anonymous visitors have the
 * principal {@code "anonymousUser"} (a String), so they resolve to null.
 */
@Component
public class CurrentUser {

    private final AppUserRepository users;

    public CurrentUser(AppUserRepository users) {
        this.users = users;
    }

    public AppUser find(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails)) {
            return null;
        }
        return users.findByUsernameIgnoreCase(authentication.getName()).orElse(null);
    }

    public AppUser require(Authentication authentication) {
        AppUser user = find(authentication);
        if (user == null) {
            throw new UsernameNotFoundException("No logged in account");
        }
        return user;
    }
}
