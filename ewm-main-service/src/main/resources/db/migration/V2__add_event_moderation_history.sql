CREATE TABLE IF NOT EXISTS event_moderation_history (
    id BIGSERIAL PRIMARY KEY,
    event_id BIGINT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    moderator_id BIGINT REFERENCES users(id),
    decision VARCHAR(20) NOT NULL,
    comment VARCHAR(2000),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_moderation_event_created
    ON event_moderation_history(event_id, created_at);
