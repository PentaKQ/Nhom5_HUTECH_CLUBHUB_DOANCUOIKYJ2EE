package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.ClubEvent;
import com.hutech.clubmanagement.entity.enums.EventStatus;
import com.hutech.clubmanagement.entity.enums.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ClubEventRepository extends JpaRepository<ClubEvent, Long> {

    @EntityGraph(attributePaths = {"club", "club.category", "createdBy"})
    Optional<ClubEvent> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"club"})
    List<ClubEvent> findByClubIdOrderByStartTimeDesc(Long clubId);

    @EntityGraph(attributePaths = {"club"})
    List<ClubEvent> findTop6ByStatusOrderByStartTimeAsc(EventStatus status);

    @EntityGraph(attributePaths = {"club"})
    @Query("SELECT e FROM ClubEvent e WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(e.location) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(e.club.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:clubId IS NULL OR e.club.id = :clubId) " +
           "AND (:eventType IS NULL OR e.eventType = :eventType) " +
           "AND (:status IS NULL OR e.status = :status)")
    Page<ClubEvent> searchEvents(@Param("keyword") String keyword,
                                 @Param("clubId") Long clubId,
                                 @Param("eventType") EventType eventType,
                                 @Param("status") EventStatus status,
                                 Pageable pageable);

    long countByClubId(Long clubId);

    long countByStatus(EventStatus status);
}
