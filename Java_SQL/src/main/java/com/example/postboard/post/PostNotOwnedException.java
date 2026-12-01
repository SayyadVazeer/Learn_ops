package com.example.postboard.post;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Only the author may change a post. Anything else is a 403. */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class PostNotOwnedException extends RuntimeException {

    public PostNotOwnedException(Long id) {
        super("Post " + id + " belongs to another account");
    }
}
