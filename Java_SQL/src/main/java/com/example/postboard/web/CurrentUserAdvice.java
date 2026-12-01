package com.example.postboard.web;

import com.example.postboard.security.CurrentUser;
import com.example.postboard.user.AppUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Every page can use ${currentUser} (the AppUser) or check it for null, so the
 * header, the post page and the form know who is looking.
 */
@ControllerAdvice
public class CurrentUserAdvice {

    private final CurrentUser currentUser;

    public CurrentUserAdvice(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @ModelAttribute("currentUser")
    public AppUser currentUser(Authentication authentication) {
        return currentUser.find(authentication);
    }
}
