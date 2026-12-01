package com.example.postboard.web;

import com.example.postboard.post.PostService;
import com.example.postboard.security.CurrentUser;
import com.example.postboard.user.AccountService;
import com.example.postboard.user.AppUser;
import com.example.postboard.user.ProfileForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final CurrentUser currentUser;
    private final AccountService accountService;
    private final PostService postService;

    public ProfileController(CurrentUser currentUser, AccountService accountService, PostService postService) {
        this.currentUser = currentUser;
        this.accountService = accountService;
        this.postService = postService;
    }

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        AppUser me = currentUser.require(authentication);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", ProfileForm.from(me));
        }
        model.addAttribute("postCount", postService.countByAuthorId(me.getId()));
        return "profile";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") ProfileForm form,
                       BindingResult binding,
                       Authentication authentication,
                       Model model,
                       RedirectAttributes redirect) {
        AppUser me = currentUser.require(authentication);

        if (accountService.emailTakenByOther(form.getEmail(), me.getId())) {
            binding.rejectValue("email", "taken", "Another account already uses that email.");
        }
        if (binding.hasErrors()) {
            model.addAttribute("postCount", postService.countByAuthorId(me.getId()));
            return "profile";
        }

        accountService.updateProfile(me, form);
        redirect.addFlashAttribute("toast", "Profile saved");
        return "redirect:/profile";
    }
}
