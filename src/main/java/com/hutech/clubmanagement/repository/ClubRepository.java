package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.Club;
import com.hutech.clubmanagement.entity.enums.ClubStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {

    boolean existsByCodeIgnoreCase(String code);

    Optional<Club> findByCodeIgnoreCase(String code);

    @EntityGraph(attributePaths = {"category", "leader"})
    Optional<Club> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"category", "leader"})
    List<Club> findByStatusOrderByNameAsc(ClubStatus status);

    @EntityGraph(attributePaths = {"category", "leader"})
    List<Club> findByLeaderIdOrderByNameAsc(Long leaderId);

    @EntityGraph(attributePaths = {"category", "leader"})
    @Query("SELECT c FROM Club c WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.code) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.shortDescription) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR c.category.id = :categoryId) " +
           "AND (:status IS NULL OR c.status = :status)")
    Page<Club> searchClubs(@Param("keyword") String keyword,
                           @Param("categoryId") Long categoryId,
                           @Param("status") ClubStatus status,
                           Pageable pageable);

    long countByStatus(ClubStatus status);

    long countByCategoryId(Long categoryId);
}
