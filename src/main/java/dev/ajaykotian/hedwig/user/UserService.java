package dev.ajaykotian.hedwig.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(UUID userId) {
        return UserResponse.from(find(userId));
    }

    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = find(userId);
        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.about() != null) {
            user.setAbout(request.about().isEmpty() ? User.DEFAULT_ABOUT : request.about());
        }
        return UserResponse.from(user);   // no save(): dirty checking sends the UPDATE at commit
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getContacts(UUID userId) {
        return users.findContactsOf(userId).stream()
                .map(UserResponse::from)
                .toList();
    }

    private User find(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }
}