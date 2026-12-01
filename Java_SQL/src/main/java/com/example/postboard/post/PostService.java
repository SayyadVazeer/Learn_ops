package com.example.postboard.post;

import com.example.postboard.user.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    /** Posts per page; change this one number to change the grid size. */
    private static final int PAGE_SIZE = 6;

    private final PostRepository repository;

    public PostService(PostRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<Post> search(String query, int page) {
        Pageable pageable = pageable(page);

        if (query == null || query.isBlank()) {
            return repository.findAll(pageable);
        }
        String term = query.trim();
        return repository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrContentContainingIgnoreCase(
                        term, term, term, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Post> mine(Long authorId, int page) {
        return repository.findByAuthorId(authorId, pageable(page));
    }

    @Transactional(readOnly = true)
    public long countByAuthorId(Long authorId) {
        return repository.countByAuthorId(authorId);
    }

    @Transactional(readOnly = true)
    public Post get(long id) {
        return repository.findById(id).orElseThrow(() -> new PostNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    /** The author comes from the logged-in account, never from the form. */
    @Transactional
    public Post create(PostForm form, AppUser author) {
        Post post = new Post();
        form.applyTo(post);
        applyAuthor(post, form, author);
        post.setLikes(0);
        return repository.save(post);
    }

    /** No explicit save(): the entity is managed, Hibernate flushes the change. */
    @Transactional
    public Post update(long id, PostForm form, AppUser editor) {
        Post post = get(id);
        requireOwner(post, editor);
        form.applyTo(post);
        applyAuthor(post, form, editor);
        return post;
    }

    @Transactional
    public void delete(long id, AppUser user) {
        Post post = get(id);
        requireOwner(post, user);
        repository.delete(post);
    }

    @Transactional
    public int like(long id) {
        Post post = get(id);
        post.setLikes(post.getLikes() + 1);
        return post.getLikes();
    }

    private static Pageable pageable(int page) {
        return PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    /**
     * Ownership always records the real account; the visible name is hidden
     * ("Anonymous") when the box was ticked, so search cannot leak it either.
     */
    private static void applyAuthor(Post post, PostForm form, AppUser author) {
        post.setAuthorId(author.getId());
        post.setAnonymous(form.isAnonymous());
        post.setAuthor(form.isAnonymous() ? "Anonymous" : author.getDisplayName());
    }

    private static void requireOwner(Post post, AppUser user) {
        if (!post.isOwnedBy(user)) {
            throw new PostNotOwnedException(post.getId());
        }
    }
}
