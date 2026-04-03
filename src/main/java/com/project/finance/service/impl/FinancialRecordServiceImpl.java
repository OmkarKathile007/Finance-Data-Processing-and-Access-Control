package com.project.finance.service.impl;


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



    @Override
    public Page<FinancialRecordResponseDTO> getAllRecords(Long userId, TransactionType type, String category, LocalDate startDate, LocalDate endDate, int page, int size) {
        //Pageable object, sorting by transaction date descending (newest first)
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionDate").descending());

        // The .map() method on a Page object applies the conversion to every item inside it
        return recordRepository.findFilteredRecords(userId, type, category, startDate, endDate, pageable)
                .map(FinancialRecordResponseDTO::new);
    }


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


}