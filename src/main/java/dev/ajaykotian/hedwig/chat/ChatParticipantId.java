package dev.ajaykotian.hedwig.chat;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record ChatParticipantId(UUID chatId, UUID userId) implements Serializable {
}