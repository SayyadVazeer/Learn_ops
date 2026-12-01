package com.example.postboard.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * What the browser sends when a post is created or edited. The author is the
 * logged-in account; the only author-related choice here is anonymity.
 */
public class PostForm {

    @NotBlank(message = "Give your post a title.")
    @Size(max = 160, message = "Titles can be at most 160 characters.")
    private String title;

    @NotBlank(message = "Write something before publishing.")
    @Size(min = 10, max = 20000, message = "Posts need between 10 and 20,000 characters.")
    private String content;

    /** Show "Anonymous" instead of the account name. */
    private boolean anonymous;

    public static PostForm from(Post post) {
        PostForm form = new PostForm();
        form.setTitle(post.getTitle());
        form.setContent(post.getContent());
        form.setAnonymous(post.isAnonymous());
        return form;
    }

    public void applyTo(Post post) {
        post.setTitle(title == null ? "" : title.trim());
        post.setContent(content == null ? "" : content.strip());
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isAnonymous() {
        return anonymous;
    }

    public void setAnonymous(boolean anonymous) {
        this.anonymous = anonymous;
    }
}
