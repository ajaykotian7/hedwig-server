package dev.ajaykotian.hedwig.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ChatParticipantRepository extends JpaRepository<ChatParticipant, ChatParticipantId> {

    List<ChatParticipant> findByUserId(UUID userId);   // "UserId" is read as user.id

    // One query: my participant rows AND their chats, newest chat first. No N+1.
    @Query("""
            select p from ChatParticipant p
            join fetch p.chat c
            where p.user.id = :userId
            order by c.lastMessageAt desc nulls last
            """)
    List<ChatParticipant> findByUserIdWithChat(UUID userId);
}