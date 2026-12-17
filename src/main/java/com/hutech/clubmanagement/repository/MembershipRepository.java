package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.Membership;
import com.hutech.clubmanagement.entity.enums.MembershipRole;
import com.hutech.clubmanagement.entity.enums.MembershipStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    @EntityGraph(attributePaths = {"club", "club.category", "user"})
    Optional<Membership> findByClubIdAndUserId(Long clubId, Long userId);

    @EntityGraph(attributePaths = {"club", "club.category", "user"})
    List<Membership> findByUserIdOrderByJoinedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"club", "user"})
    List<Membership> findByUserIdAndStatus(Long userId, MembershipStatus status);

    @EntityGraph(attributePaths = {"club", "user"})
    List<Membership> findByClubIdAndStatusOrderByJoinedAtDesc(Long clubId, MembershipStatus status);

    @EntityGraph(attributePaths = {"club", "user"})
    List<Membership> findByClubIdOrderByStatusAscJoinedAtDesc(Long clubId);

    @EntityGraph(attributePaths = {"club", "club.category"})
    @Query("SELECT m FROM Membership m WHERE m.user.id = :userId AND m.status = 'APPROVED' AND m.roleInClub IN :roles")
    List<Membership> findManagedMemberships(@Param("userId") Long userId, @Param("roles") List<MembershipRole> roles);

    long countByClubIdAndStatus(Long clubId, MembershipStatus status);

    long countByStatus(MembershipStatus status);
}
