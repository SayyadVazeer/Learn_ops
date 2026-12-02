package com.example.postboard.web;

import com.example.postboard.post.Post;
import com.example.postboard.post.PostForm;
import com.example.postboard.post.PostNotOwnedException;
import com.example.postboard.post.PostService;
import com.example.postboard.security.CurrentUser;
import com.example.postboard.user.AppUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final CurrentUser currentUser;

    public PostController(PostService postService, CurrentUser currentUser) {
        this.postService = postService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String query,
                       @RequestParam(name = "page", defaultValue = "0") int page,
                       Model model) {
        Page<Post> posts = postService.search(query, page);

        model.addAttribute("posts", posts);
        model.addAttribute("q", query);
        model.addAttribute("pageNumbers", pageNumbers(posts));
        model.addAttribute("totalPosts", postService.count());
        return "index";
    }

    /** Everything this account wrote, anonymous posts included. */
    @GetMapping("/mine")
    public String mine(@RequestParam(name = "page", defaultValue = "0") int page,
                       Authentication authentication,
                       Model model) {
        AppUser me = currentUser.require(authentication);
        Page<Post> posts = postService.mine(me.getId(), page);
        model.addAttribute("posts", posts);
        model.addAttribute("pageNumbers", pageNumbers(posts));
        return "my-posts";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("post", postService.get(id));
        return "post";
    }

    @GetMapping("/new")
    public String createForm(Authentication authentication, Model model) {
        if (currentUser.require(authentication).isGuest()) {
            return "redirect:/login?posting";
        }
        model.addAttribute("form", new PostForm());
        model.addAttribute("mode", "create");
        model.addAttribute("formAction", "/posts");
        return "post-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PostForm form,
                         BindingResult binding,
                         Model model,
                         Authentication authentication,
                         RedirectAttributes redirect) {
        // Guests can read and like, but publishing needs a real account.
        AppUser author = currentUser.require(authentication);
        if (author.isGuest()) {
            return "redirect:/login?posting";
        }
        if (binding.hasErrors()) {
            model.addAttribute("mode", "create");
            model.addAttribute("formAction", "/posts");
            return "post-form";
        }
        Post post = postService.create(form, author);
        redirect.addFlashAttribute("toast", "Post published");
        return "redirect:/posts/" + post.getId();
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Authentication authentication, Model model) {
        Post post = postService.get(id);
        requireOwner(post, authentication);
        model.addAttribute("form", PostForm.from(post));
        model.addAttribute("mode", "edit");
        model.addAttribute("postId", post.getId());
        model.addAttribute("formAction", "/posts/" + post.getId());
        return "post-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("form") PostForm form,
                         BindingResult binding,
                         Model model,
                         Authentication authentication,
                         RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("mode", "edit");
            model.addAttribute("postId", id);
            model.addAttribute("formAction", "/posts/" + id);
            return "post-form";
        }
        postService.update(id, form, currentUser.require(authentication));
        redirect.addFlashAttribute("toast", "Changes saved");
        return "redirect:/posts/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, Authentication authentication, RedirectAttributes redirect) {
        postService.delete(id, currentUser.require(authentication));
        redirect.addFlashAttribute("toast", "Post deleted");
        return "redirect:/posts";
    }

    private static List<Integer> pageNumbers(Page<Post> posts) {
        return IntStream.range(0, posts.getTotalPages()).boxed().toList();
    }

    private void requireOwner(Post post, Authentication authentication) {
        if (!post.isOwnedBy(currentUser.find(authentication))) {
            throw new PostNotOwnedException(post.getId());
        }
    }
}
