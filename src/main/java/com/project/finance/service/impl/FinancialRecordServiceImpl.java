package com.project.finance.service.impl;


import com.project.finance.dto.DashboardSummaryDTO;
import com.project.finance.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.project.finance.dto.FinancialRecordRequestDTO;
import com.project.finance.dto.FinancialRecordResponseDTO;
import com.project.finance.model.FinancialRecord;
import com.project.finance.model.TransactionType;
import com.project.finance.model.User;
import com.project.finance.repository.FinancialRecordRepository;
import com.project.finance.repository.UserRepository;
import com.project.finance.service.FinancialRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//import static jdk.internal.jrtfs.JrtFileAttributeView.AttrID.size;

@Service
public class FinancialRecordServiceImpl implements FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    public FinancialRecordServiceImpl(FinancialRecordRepository recordRepository, UserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    @Override
    public FinancialRecordResponseDTO createRecord(FinancialRecordRequestDTO requestDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        FinancialRecord record = new FinancialRecord(
                requestDTO.getAmount(),
                requestDTO.getType(),
                requestDTO.getCategory(),
                requestDTO.getTransactionDate(),
                requestDTO.getNotes(),
                user
        );

        FinancialRecord savedRecord = recordRepository.save(record);
        return new FinancialRecordResponseDTO(savedRecord);
    }



//    @Override
//    public Page<FinancialRecordResponseDTO> getAllRecords(Long userId, Role role, TransactionType type, String category, LocalDate startDate, LocalDate endDate, String keyword, int page, int size) {
//        //Pageable object, sorting by transaction date descending (newest first)
//        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionDate").descending());
//
//        Long queryUserId = (role == Role.ADMIN) ? null : userId;
//
//        // Pass the keyword into the repository call
//        return recordRepository.findFilteredRecords(queryUserId, type, category, startDate, endDate, keyword, pageable)
//                .map(FinancialRecordResponseDTO::new);
//    }


    @Override
    public Map<String, BigDecimal> getDashboardSummary(Long userId) {
        BigDecimal totalIncome = recordRepository.calculateTotalByTypeAndUserId(TransactionType.INCOME, userId);
        BigDecimal totalExpense = recordRepository.calculateTotalByTypeAndUserId(TransactionType.EXPENSE, userId);
        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> summary = new HashMap<>();
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpense", totalExpense);
        summary.put("netBalance", netBalance);

        return summary;
    }

    @Override
    public Page<FinancialRecordResponseDTO> getAllRecords(Long userId, Role role, TransactionType type, String category, LocalDate startDate, LocalDate endDate, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionDate").descending());

        Long queryUserId = (role == Role.ADMIN||role==Role.ANALYST) ? null : userId;

        // Pass the keyword into the repository call
        return recordRepository.findFilteredRecords(queryUserId, type, category, startDate, endDate, keyword, pageable)
                .map(FinancialRecordResponseDTO::new);
    }

    @Override
    public FinancialRecordResponseDTO updateRecord(Long id, FinancialRecordRequestDTO requestDTO, Long userId) {
        // Fetch the record ONLY if it belongs to the logged-in user
        FinancialRecord record = recordRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Record not found or you do not have permission to modify it"));


        record.setAmount(requestDTO.getAmount());
        record.setType(requestDTO.getType());
        record.setCategory(requestDTO.getCategory());
        record.setTransactionDate(requestDTO.getTransactionDate());
        record.setNotes(requestDTO.getNotes());


        FinancialRecord updatedRecord = recordRepository.save(record);
        return new FinancialRecordResponseDTO(updatedRecord);
    }

    @Override
    public void deleteRecord(Long id, Long userId) {
        // Ensure the record exists and belongs to the user before deleting
        FinancialRecord record = recordRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Record not found or you do not have permission to delete it"));

        recordRepository.delete(record);
    }



//    @Override
//    public Page<FinancialRecordResponseDTO> getAllRecords(Long userId, Role role, TransactionType type, String category, LocalDate startDate, LocalDate endDate, int page, int size) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionDate").descending());
//
//        // If Admin, pass null for userId to fetch ALL records
//        Long queryUserId = (role == Role.ADMIN) ? null : userId;
//
//        return recordRepository.findFilteredRecords(queryUserId, type, category, startDate, endDate, pageable)
//                .map(FinancialRecordResponseDTO::new);
//    }




    @Override
    public DashboardSummaryDTO getDashboardSummary(Long userId, Role role) {
        Long queryUserId = (role == Role.ADMIN)||(role == Role.ANALYST) ||(role == Role.VIEWER)  ? null : userId;

        // standard totals
        BigDecimal totalIncome = recordRepository.calculateTotalByTypeAndUserId(TransactionType.INCOME, queryUserId);
        BigDecimal totalExpense = recordRepository.calculateTotalByTypeAndUserId(TransactionType.EXPENSE, queryUserId);
        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        // Get category-wise expenses
        List<FinancialRecordRepository.CategoryTotal> categoryTotals =
                recordRepository.findCategoryWiseTotals(TransactionType.EXPENSE, queryUserId);

        //  Convert List of projections into a Map<String, BigDecimal>
        Map<String, BigDecimal> expensesByCategory = new HashMap<>();
        for (FinancialRecordRepository.CategoryTotal ct : categoryTotals) {
            expensesByCategory.put(ct.getCategory(), ct.getTotal());
        }
        //  Get Trends (Passing the enum as a String for the native query)
        Map<String, BigDecimal> monthlyTrends = new HashMap<>();
        for (FinancialRecordRepository.AggregateResult ar : recordRepository.findMonthlyTrends(TransactionType.EXPENSE.name())) {
            monthlyTrends.put(ar.getLabel(), ar.getTotal());
        }

        Map<String, BigDecimal> weeklyTrends = new HashMap<>();
        for (FinancialRecordRepository.AggregateResult ar : recordRepository.findWeeklyTrends(TransactionType.EXPENSE.name())) {
            weeklyTrends.put(ar.getLabel(), ar.getTotal());
        }

        //  Get Recent Activity
        List<FinancialRecordResponseDTO> recentActivity = recordRepository.findTop5ByOrderByTransactionDateDesc()
                .stream()
                .map(FinancialRecordResponseDTO::new)
                .collect(Collectors.toList());

        return new DashboardSummaryDTO(totalIncome, totalExpense, netBalance, expensesByCategory,monthlyTrends,weeklyTrends,recentActivity);
    }

    @Override
    public FinancialRecordResponseDTO updateRecord(Long id, FinancialRecordRequestDTO requestDTO, Long userId, Role role) {
        // Use findById instead of findByIdAndUserId so Admins can fetch any record
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Record not found"));

        // Enforce data isolation: If not admin, you must own the record
        if (role != Role.ADMIN && !record.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You do not have permission to modify this record");
        }

        record.setAmount(requestDTO.getAmount());
        record.setType(requestDTO.getType());
        record.setCategory(requestDTO.getCategory());
        record.setTransactionDate(requestDTO.getTransactionDate());
        record.setNotes(requestDTO.getNotes());

        return new FinancialRecordResponseDTO(recordRepository.save(record));
    }

    @Override
    public void deleteRecord(Long id, Long userId, Role role) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Record not found"));

        if (role != Role.ADMIN && !record.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You do not have permission to delete this record");
        }

        recordRepository.delete(record);
    }


}