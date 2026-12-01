package com.example.postboard.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Without this, Spring Boot would serve templates/index.html itself for "/"
 * (the welcome page), without the model the template needs. A redirect is
 * simpler and gives the list page a real URL.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/posts";
    }
}
