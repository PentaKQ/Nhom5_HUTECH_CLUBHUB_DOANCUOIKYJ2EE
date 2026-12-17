package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.User;
import com.hutech.clubmanagement.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByStudentCodeIgnoreCase(String studentCode);

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:identifier) OR LOWER(u.studentCode) = LOWER(:identifier)")
    Optional<User> findByEmailOrStudentCode(@Param("identifier") String identifier);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByStudentCodeIgnoreCase(String studentCode);

    List<User> findByRoleOrderByFullNameAsc(Role role);

    List<User> findAllByOrderByFullNameAsc();

    @Query("SELECT u FROM User u WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:role IS NULL OR u.role = :role)")
    Page<User> searchUsers(@Param("keyword") String keyword, @Param("role") Role role, Pageable pageable);

    long countByRole(Role role);
}
