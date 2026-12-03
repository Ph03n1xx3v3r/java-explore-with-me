package ru.practicum.ewm.main.dto;

import ru.practicum.ewm.main.model.ModerationDecision;

import java.time.LocalDateTime;

public record ModerationHistoryDto(
        Long id,
        Long eventId,
        Long moderatorId,
        ModerationDecision decision,
        String comment,
        LocalDateTime createdAt
) {
}
