package dev.ajaykotian.hedwig.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByPhoneNumber(String phoneNumber);

    // The New chat list: everyone except me who has set up a profile, A–Z ignoring case.
    @Query("""
            select u from User u
            where u.id <> :userId and u.name is not null
            order by lower(u.name)
            """)
    List<User> findContactsOf(UUID userId);
}
