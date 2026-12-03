package ru.practicum.ewm.main.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModerationDecisionRequest(
        Long moderatorId,
        @NotBlank @Size(max = 2000) String comment
) {
}
