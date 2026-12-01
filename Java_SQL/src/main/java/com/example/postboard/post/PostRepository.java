package com.example.postboard.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrContentContainingIgnoreCase(
            String title, String author, String content, Pageable pageable);

    Page<Post> findByAuthorId(Long authorId, Pageable pageable);

    long countByAuthorId(Long authorId);
}
