package ru.practicum.ewm.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.ewm.main.model.EventModerationEntity;

import java.util.List;

public interface EventModerationRepository extends JpaRepository<EventModerationEntity, Long> {

    List<EventModerationEntity> findAllByEvent_IdOrderByCreatedAtAscIdAsc(Long eventId);
}
