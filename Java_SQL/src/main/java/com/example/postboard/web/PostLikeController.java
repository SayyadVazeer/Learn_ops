package com.example.postboard.web;

import com.example.postboard.post.PostService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Called by static/js/app.js with fetch(); returns { "id": 1, "likes": 3 }. */
@RestController
@RequestMapping("/api/posts")
public class PostLikeController {

    private final PostService postService;

    public PostLikeController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping("/{id}/like")
    public LikeResponse like(@PathVariable long id) {
        return new LikeResponse(id, postService.like(id));
    }

    public record LikeResponse(long id, int likes) {
    }
}
