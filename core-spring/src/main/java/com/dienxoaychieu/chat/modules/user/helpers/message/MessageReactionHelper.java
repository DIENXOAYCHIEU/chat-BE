package com.dienxoaychieu.chat.modules.user.helpers.message;

import com.dienxoaychieu.chat.core.entities.MessageReaction;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.repositories.MessageReactionRepository;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageReactionSummary;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Tổng hợp và gắn danh sách cảm xúc (reaction) vào MessageResponse
@Component
@RequiredArgsConstructor
public class MessageReactionHelper {

    private final MessageReactionRepository messageReactionRepository;

    // Bổ sung danh sách cảm xúc tổng hợp theo từng emoji cho tập hợp tin nhắn (tránh N+1 query)
    public void enrichReactions(Collection<MessageResponse> responses, Long currentUserId) {
        if (responses == null || responses.isEmpty()) {
            return;
        }
        List<Long> messageIds = responses.stream()
                .filter(Objects::nonNull)
                .filter(r -> !Boolean.TRUE.equals(r.getIsDeleted()))
                .map(MessageResponse::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (messageIds.isEmpty()) {
            return;
        }

        Map<Long, List<MessageReaction>> byMessageId = messageReactionRepository
                .findAllByMessageIdInWithUser(messageIds)
                .stream()
                .collect(Collectors.groupingBy(r -> r.getMessage().getId()));

        for (MessageResponse response : responses) {
            List<MessageReaction> reactions = byMessageId.getOrDefault(response.getId(), Collections.emptyList());
            response.setReactions(toSummaries(reactions, currentUserId));
        }
    }

    // Tổng hợp danh sách cảm xúc của một tin nhắn theo từng emoji
    public List<MessageReactionSummary> getMessageReactionSummaries(Long messageId, Long currentUserId) {
        List<MessageReaction> reactions = messageReactionRepository.findAllByMessageIdInWithUser(List.of(messageId));
        return toSummaries(reactions, currentUserId);
    }

    private List<MessageReactionSummary> toSummaries(List<MessageReaction> reactions, Long currentUserId) {
        if (reactions == null || reactions.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, List<MessageReaction>> groupedByEmoji = new LinkedHashMap<>();
        for (MessageReaction reaction : reactions) {
            groupedByEmoji.computeIfAbsent(reaction.getEmoji(), ignored -> new ArrayList<>()).add(reaction);
        }

        List<MessageReactionSummary> summaries = new ArrayList<>(groupedByEmoji.size());
        for (Map.Entry<String, List<MessageReaction>> entry : groupedByEmoji.entrySet()) {
            List<MessageReaction> group = entry.getValue();
            boolean reactedByMe = currentUserId != null && group.stream()
                    .anyMatch(r -> r.getUser() != null && currentUserId.equals(r.getUser().getId()));

            List<MessageReactionSummary.ReactionUserDto> users = group.stream()
                    .map(MessageReaction::getUser)
                    .filter(Objects::nonNull)
                    .map(this::toReactionUser)
                    .toList();

            summaries.add(MessageReactionSummary.builder()
                    .emoji(entry.getKey())
                    .count(group.size())
                    .reactedByCurrentUser(reactedByMe)
                    .users(users)
                    .build());
        }
        return summaries;
    }

    private MessageReactionSummary.ReactionUserDto toReactionUser(User user) {
        String displayName = (user.getName() != null && !user.getName().isBlank())
                ? user.getName()
                : user.getUsername();
        return MessageReactionSummary.ReactionUserDto.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .name(displayName)
                .avatar(user.getAvatar())
                .build();
    }
}
