package com.project.finance.repository;



import com.project.finance.model.FinancialRecord;
import com.project.finance.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {


    List<FinancialRecord> findAllByUserId(Long userId);


    Optional<FinancialRecord> findByIdAndUserId(Long id, Long userId);

    // Custom JPQL query for dashboard aggregations
    // COALESCE ensures we get 0 instead of null if there are no records
    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FinancialRecord f WHERE f.user.id = :userId AND f.type = :type")
    BigDecimal calculateTotalByTypeAndUserId(@Param("type") TransactionType type, @Param("userId") Long userId);
}