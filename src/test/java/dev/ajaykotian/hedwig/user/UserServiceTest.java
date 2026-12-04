package dev.ajaykotian.hedwig.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/** Plain JUnit + Mockito: no Spring, no database. Checks the service's rules. */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final UUID ME = UUID.randomUUID();

    @Mock
    UserRepository users;

    @InjectMocks
    UserService service;   // Mockito calls new UserService(users) with the mock above

    @Test
    void updateProfileChangesOnlyTheFieldsThatWereSent() {
        User me = new User("+919999999999");
        me.setName("Ajay");
        when(users.findById(ME)).thenReturn(Optional.of(me));

        service.updateProfile(ME, new UpdateProfileRequest(null, "Busy"));

        assertThat(me.getName()).isEqualTo("Ajay");   // null name = unchanged
        assertThat(me.getAbout()).isEqualTo("Busy");
    }

    @Test
    void blankAboutFallsBackToTheDefault() {
        User me = new User("+919999999999");
        me.setAbout("Busy");
        when(users.findById(ME)).thenReturn(Optional.of(me));

        service.updateProfile(ME, new UpdateProfileRequest(null, "   "));

        assertThat(me.getAbout()).isEqualTo(User.DEFAULT_ABOUT);
    }

    @Test
    void unknownUserThrowsUserNotFound() {
        when(users.findById(ME)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMe(ME))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User " + ME + " not found");
    }
}