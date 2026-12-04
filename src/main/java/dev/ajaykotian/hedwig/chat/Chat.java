package dev.ajaykotian.hedwig.chat;

import dev.ajaykotian.hedwig.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chats")
public class Chat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String directKey;

    private String lastMessageText;

    private Instant lastMessageAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_sender_id")
    private User lastSender;

    @CreationTimestamp
    private Instant createdAt;

    protected Chat() {
    }

    public Chat(String directKey) {
        this.directKey = directKey;
    }

    /**
     * Both users get the same key: the two ids sorted as strings, joined with "_", like Chat.idFor on Android.
     * Compare the strings, not the UUIDs: UUID.compareTo uses signed numbers and disagrees with Postgres.
     */
    public static String directKeyFor(UUID userA, UUID userB) {
        String a = userA.toString();
        String b = userB.toString();
        return a.compareTo(b) <= 0 ? a + "_" + b : b + "_" + a;
    }

    public UUID getId() {
        return id;
    }

    public String getDirectKey() {
        return directKey;
    }

    public String getLastMessageText() {
        return lastMessageText;
    }

    public Instant getLastMessageAt() {
        return lastMessageAt;
    }

    public User getLastSender() {
        return lastSender;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
