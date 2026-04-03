package com.project.finance.repository;



import com.project.finance.model.FinancialRecord;
import com.project.finance.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {
    public interface CategoryTotal {
        String getCategory();
        BigDecimal getTotal();
    }

    List<FinancialRecord> findAllByUserId(Long userId);


    Optional<FinancialRecord> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FinancialRecord f WHERE (:userId IS NULL OR f.user.id = :userId) AND f.type = :type")
    BigDecimal calculateTotalByTypeAndUserId(@Param("type") TransactionType type, @Param("userId") Long userId);

    @Query("SELECT f FROM FinancialRecord f WHERE (:userId IS NULL OR f.user.id = :userId) " +
            "AND (:type IS NULL OR f.type = :type) " +
            "AND (CAST(:category AS text) IS NULL OR LOWER(f.category) LIKE LOWER(CONCAT('%', CAST(:category AS text), '%'))) " +
            "AND (CAST(:startDate AS date) IS NULL OR f.transactionDate >= :startDate) " +
            "AND (CAST(:endDate AS date) IS NULL OR f.transactionDate <= :endDate) " +
            "AND (CAST(:keyword AS text) IS NULL OR LOWER(f.category) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%')) OR LOWER(f.notes) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%')))")
    Page<FinancialRecord> findFilteredRecords(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("keyword") String keyword, // <-- NEW PARAMETER
            Pageable pageable
    );


    @Query("SELECT f.category AS category, SUM(f.amount) AS total " +
            "FROM FinancialRecord f " +
            "WHERE (:userId IS NULL OR f.user.id = :userId) AND f.type = :type " +
            "GROUP BY f.category")
    List<CategoryTotal> findCategoryWiseTotals(@Param("type") TransactionType type, @Param("userId") Long userId);



}