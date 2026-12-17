package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.ClubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClubCategoryRepository extends JpaRepository<ClubCategory, Long> {

    Optional<ClubCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<ClubCategory> findAllByOrderByNameAsc();
}
