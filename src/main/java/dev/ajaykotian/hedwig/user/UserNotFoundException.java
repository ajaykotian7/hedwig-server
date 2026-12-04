package dev.ajaykotian.hedwig.user;

import dev.ajaykotian.hedwig.error.NotFoundException;

import java.util.UUID;

/**
 * Thrown by the user service.
 */
public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(UUID id) {
        super("User " + id + " not found");
    }
}