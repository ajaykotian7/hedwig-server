package dev.ajaykotian.hedwig.chat;

import dev.ajaykotian.hedwig.TestcontainersConfiguration;
import dev.ajaykotian.hedwig.user.User;
import dev.ajaykotian.hedwig.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
class ChatRepositoriesTest {

    @Autowired
    UserRepository users;
    @Autowired
    ChatRepository chats;
    @Autowired
    ChatParticipantRepository participants;
    @Autowired
    MessageRepository messages;
    @Autowired
    EntityManager em;

    @Test
    void savesAndLoadsAChatWithMessages() {
        User ajay = users.save(new User("+919999999999"));
        User riya = users.save(new User("+919999999998"));
        riya.setName("Riya");

        Chat chat = chats.save(new Chat(Chat.directKeyFor(ajay.getId(), riya.getId())));
        participants.save(new ChatParticipant(chat, ajay));
        participants.save(new ChatParticipant(chat, riya));
        messages.save(new Message(UUID.randomUUID(), chat, riya, "hi"));
        messages.save(new Message(UUID.randomUUID(), chat, ajay, "hello"));

        em.flush();   // send all pending SQL to the database now
        em.clear();   // forget every loaded entity, so the reads below really hit the database

        assertThat(users.findByPhoneNumber("+919999999998").get().getAbout()).isEqualTo(User.DEFAULT_ABOUT);
        List<ChatParticipant> mine = participants.findByUserId(ajay.getId());
        assertThat(mine).hasSize(1);
        assertThat(mine.getFirst().getChat().getDirectKey()).isEqualTo(chat.getDirectKey());
        assertThat(messages.findTop50ByChatIdOrderByCreatedAtDesc(chat.getId())).hasSize(2);
        assertThat(chats.findByDirectKey(Chat.directKeyFor(riya.getId(), ajay.getId()))).isPresent();
    }

    @Test
    void lazyChatsCauseNPlusOneQueries() {
        UUID ajayId = givenAjayWithThreeChats();
        Statistics stats = freshStatistics();

        List<ChatParticipant> mine = participants.findByUserId(ajayId);   // 1 query
        mine.forEach(p -> p.getChat().getLastMessageText());              // +1 query per chat

        assertThat(stats.getPrepareStatementCount()).isEqualTo(1 + 3);
    }

    @Test
    void joinFetchLoadsTheChatsInOneQuery() {
        UUID ajayId = givenAjayWithThreeChats();
        Statistics stats = freshStatistics();

        List<ChatParticipant> mine = participants.findByUserIdWithChat(ajayId);   // 1 query
        mine.forEach(p -> p.getChat().getLastMessageText());                      // already loaded: 0 queries

        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    /** Ajay plus three other users, one chat with each. Returns Ajay's id. */
    private UUID givenAjayWithThreeChats() {
        User ajay = users.save(new User("+919999999999"));
        for (String phone : List.of("+919999999998", "+919999999997", "+919999999996")) {
            User other = users.save(new User(phone));
            Chat chat = chats.save(new Chat(Chat.directKeyFor(ajay.getId(), other.getId())));
            participants.save(new ChatParticipant(chat, ajay));
            participants.save(new ChatParticipant(chat, other));
        }
        em.flush();
        em.clear();   // empty the persistence context, so every chat must come from the database again
        return ajay.getId();
    }

    /** Hibernate's statement counter, reset to zero so only the code after this call is counted. */
    private Statistics freshStatistics() {
        Statistics stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        return stats;
    }
}