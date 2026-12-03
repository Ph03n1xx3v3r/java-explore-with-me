package ru.practicum.ewm.main.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_moderation_history", indexes = {
        @Index(name = "idx_moderation_event_created", columnList = "event_id, created_at")
})
public class EventModerationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventEntity event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "moderator_id")
    private UserEntity moderator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModerationDecision decision;

    @Column(length = 2000)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected EventModerationEntity() {
    }

    public EventModerationEntity(EventEntity event, UserEntity moderator, ModerationDecision decision,
                                 String comment) {
        this.event = event;
        this.moderator = moderator;
        this.decision = decision;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return event.getId();
    }

    public Long getModeratorId() {
        return moderator == null ? null : moderator.getId();
    }

    public ModerationDecision getDecision() {
        return decision;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
