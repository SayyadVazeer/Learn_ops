package com.example.postboard.web;

import com.example.postboard.user.AccountService;
import com.example.postboard.user.AppUser;
import com.example.postboard.user.SignupForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Login is handled by Spring Security (POST /login); this controller renders
 * the page, handles signup (no email needed) and the guest shortcut.
 */
@Controller
public class AuthController {

    private final AccountService accountService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(AccountService accountService,
                          AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository) {
        this.accountService = accountService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(name = "error", required = false) String error,
                            @RequestParam(name = "logout", required = false) String logout,
                            @RequestParam(name = "expired", required = false) String expired,
                            @RequestParam(name = "posting", required = false) String posting,
                            @RequestParam(name = "username", required = false) String username,
                            Model model) {
        model.addAttribute("error", error != null);
        model.addAttribute("loggedOut", logout != null);
        model.addAttribute("expired", expired != null);
        model.addAttribute("posting", posting != null);
        model.addAttribute("username", username);
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("form", new SignupForm());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("form") SignupForm form,
                         BindingResult binding,
                         HttpServletRequest request,
                         HttpServletResponse response,
                         RedirectAttributes redirect) {

        if (!form.passwordsMatch()) {
            binding.rejectValue("passwordConfirm", "mismatch", "The two passwords do not match.");
        }
        if (accountService.usernameTaken(form.getUsername())) {
            binding.rejectValue("username", "taken", "That username is already taken.");
        }
        if (binding.hasErrors()) {
            return "signup";
        }

        AppUser user;
        try {
            user = accountService.register(form);
        } catch (DataIntegrityViolationException race) {
            // two signups with the same name at the same moment
            binding.rejectValue("username", "taken", "That username is already taken.");
            return "signup";
        }

        // authenticate through the manager so the BCrypt hash is really checked
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(user.getUsername(), form.getPassword()));
        saveContext(authentication, request, response);

        redirect.addFlashAttribute("toast", "Welcome, " + user.getUsername() + "!");
        return "redirect:/posts";
    }

    /** One click, no form: a fresh guest account per visit, already signed in. */
    @PostMapping("/guest")
    public String continueAsGuest(HttpServletRequest request,
                                 HttpServletResponse response,
                                 RedirectAttributes redirect) {
        AppUser guest = accountService.createGuest();

        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                User.withUsername(guest.getUsername())
                        .password(guest.getPasswordHash())
                        .authorities(guest.getRole())
                        .build(),
                null,
                java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(guest.getRole())));
        saveContext(authentication, request, response);

        redirect.addFlashAttribute("toast", "You are browsing as a guest");
        return "redirect:/posts";
    }

    private void saveContext(Authentication authentication,
                             HttpServletRequest request, HttpServletResponse response) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
