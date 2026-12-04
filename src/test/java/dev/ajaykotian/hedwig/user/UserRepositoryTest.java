package dev.ajaykotian.hedwig.user;

import dev.ajaykotian.hedwig.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The query against a real Postgres.
 */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
class UserRepositoryTest {

    @Autowired
    UserRepository users;

    @Test
    void contactsAreEveryoneElseWithANameSortedIgnoringCase() {
        User me = users.save(named("+919999999999", "Ajay"));
        users.save(named("+919999999998", "riya"));
        users.save(named("+919999999997", "Kabir"));
        users.save(named("+919999999996", "aman"));
        users.save(new User("+919999999995"));   // hasn't set up a profile: no name

        // No flush needed: Hibernate sends the queued INSERTs before running a query on users.
        List<String> names = users.findContactsOf(me.getId()).stream()
                .map(User::getName)
                .toList();

        assertThat(names).containsExactly("aman", "Kabir", "riya");
    }

    private static User named(String phoneNumber, String name) {
        User user = new User(phoneNumber);
        user.setName(name);
        return user;
    }
}