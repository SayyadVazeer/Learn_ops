package com.example.postboard.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The post list is no longer the front door: a visitor lands on the login page,
 * and somebody already signed in goes straight to the posts. (Without a mapping
 * for "/", Spring Boot would serve templates/index.html as the welcome page,
 * without the model it needs.)
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        boolean signedIn = authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserDetails;
        return signedIn ? "redirect:/posts" : "redirect:/login";
    }
}
