package dev.ajaykotian.hedwig.user;

import jakarta.validation.constraints.Size;

/** Body of PATCH /api/me. A null field means "leave it unchanged". */
public record UpdateProfileRequest(
        @Size(min = 1, max = 25, message = "must be 1 to 25 characters") String name,
        @Size(max = 139, message = "must be at most 139 characters") String about) {

    // Runs before validation, even when Jackson creates the record.
    public UpdateProfileRequest {
        if (name != null) name = name.strip();
        if (about != null) about = about.replace('\n', ' ').strip();
    }
}