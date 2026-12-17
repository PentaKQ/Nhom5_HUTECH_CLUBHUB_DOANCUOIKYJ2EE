package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.EventRegistration;
import com.hutech.clubmanagement.entity.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    @EntityGraph(attributePaths = {"event", "event.club", "user"})
    Optional<EventRegistration> findByEventIdAndUserId(Long eventId, Long userId);

    @EntityGraph(attributePaths = {"event", "event.club"})
    List<EventRegistration> findByUserIdOrderByRegisteredAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "event"})
    List<EventRegistration> findByEventIdOrderByRegisteredAtAsc(Long eventId);

    long countByEventIdAndStatusIn(Long eventId, List<RegistrationStatus> statuses);

    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);

    @Query("SELECT COALESCE(SUM(er.event.trainingPoints), 0) FROM EventRegistration er " +
           "WHERE er.user.id = :userId AND er.status = 'ATTENDED'")
    Integer sumTrainingPointsByUserId(@Param("userId") Long userId);
}
