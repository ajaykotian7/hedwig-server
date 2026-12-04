package dev.ajaykotian.hedwig.user;

import java.util.UUID;

/**
 * Api Response Object for User entity
 */
public record UserResponse(UUID id, String phoneNumber, String name, String about) {

    static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getPhoneNumber(), user.getName(), user.getAbout());
    }
}