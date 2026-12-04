package dev.ajaykotian.hedwig.chat;

import dev.ajaykotian.hedwig.user.User;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "chat_participants")
public class ChatParticipant {

    @EmbeddedId
    private ChatParticipantId id;

    @MapsId("chatId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id")
    private Chat chat;

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private int unreadCount;

    private Instant lastReadAt;

    protected ChatParticipant() {
    }

    public ChatParticipant(Chat chat, User user) {
        this.id = new ChatParticipantId(chat.getId(), user.getId());
        this.chat = chat;
        this.user = user;
    }

    public ChatParticipantId getId() {
        return id;
    }

    public Chat getChat() {
        return chat;
    }

    public User getUser() {
        return user;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public Instant getLastReadAt() {
        return lastReadAt;
    }
}