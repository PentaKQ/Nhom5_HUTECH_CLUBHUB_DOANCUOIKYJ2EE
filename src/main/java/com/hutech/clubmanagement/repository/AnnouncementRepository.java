package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.Announcement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @EntityGraph(attributePaths = {"club", "createdBy"})
    List<Announcement> findTop6ByOrderByPinnedDescCreatedAtDesc();

    @EntityGraph(attributePaths = {"club", "createdBy"})
    List<Announcement> findByClubIdOrderByPinnedDescCreatedAtDesc(Long clubId);

    @EntityGraph(attributePaths = {"club", "createdBy"})
    @Query("SELECT a FROM Announcement a WHERE a.club IS NULL OR a.club.id IN :clubIds ORDER BY a.pinned DESC, a.createdAt DESC")
    List<Announcement> findRelevantForStudent(@Param("clubIds") List<Long> clubIds);

    @EntityGraph(attributePaths = {"club", "createdBy"})
    List<Announcement> findByClubIsNullOrderByPinnedDescCreatedAtDesc();

    @EntityGraph(attributePaths = {"club", "createdBy"})
    List<Announcement> findAllByOrderByPinnedDescCreatedAtDesc();
}
