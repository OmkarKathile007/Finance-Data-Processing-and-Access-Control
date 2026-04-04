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
    public interface AggregateResult {
        String getLabel();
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
            @Param("keyword") String keyword,
            Pageable pageable
    );


    @Query("SELECT f.category AS category, SUM(f.amount) AS total " +
            "FROM FinancialRecord f " +
            "WHERE (:userId IS NULL OR f.user.id = :userId) AND f.type = :type " +
            "GROUP BY f.category")
    List<CategoryTotal> findCategoryWiseTotals(@Param("type") TransactionType type, @Param("userId") Long userId);

    // Fetch 5 most recent records globally
    List<FinancialRecord> findTop5ByOrderByTransactionDateDesc();

    //  query for Monthly trends (Last 6 months)
    @Query(value = "SELECT TO_CHAR(transaction_date, 'YYYY-MM') AS label, SUM(amount) AS total " +
            "FROM financial_records WHERE type = :typeString AND is_deleted = false " +
            "GROUP BY label ORDER BY label DESC LIMIT 6", nativeQuery = true)
    List<AggregateResult> findMonthlyTrends(@Param("typeString") String typeString);

    //  query for Weekly trends (Last 4 weeks)
    @Query(value = "SELECT TO_CHAR(transaction_date, 'IYYY-IW') AS label, SUM(amount) AS total " +
            "FROM financial_records WHERE type = :typeString AND is_deleted = false " +
            "GROUP BY label ORDER BY label DESC LIMIT 4", nativeQuery = true)
    List<AggregateResult> findWeeklyTrends(@Param("typeString") String typeString);



}