package com.hutech.clubmanagement.repository;

import com.hutech.clubmanagement.entity.FundTransaction;
import com.hutech.clubmanagement.entity.enums.TransactionType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface FundTransactionRepository extends JpaRepository<FundTransaction, Long> {

    @EntityGraph(attributePaths = {"club", "recordedBy"})
    List<FundTransaction> findByClubIdOrderByTransactionDateDescCreatedAtDesc(Long clubId);

    @EntityGraph(attributePaths = {"club", "recordedBy"})
    List<FundTransaction> findAllByOrderByTransactionDateDescCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FundTransaction f WHERE f.club.id = :clubId AND f.type = :type")
    BigDecimal sumByClubAndType(@Param("clubId") Long clubId, @Param("type") TransactionType type);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FundTransaction f WHERE f.type = :type")
    BigDecimal sumAllByType(@Param("type") TransactionType type);
}
