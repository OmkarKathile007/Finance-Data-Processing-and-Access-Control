package com.project.finance.service.impl;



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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public List<FinancialRecordResponseDTO> getAllRecords(Long userId) {
        // Fetch entities and map them to DTOs
        return recordRepository.findAllByUserId(userId).stream()
                .map(FinancialRecordResponseDTO::new)
                .collect(Collectors.toList());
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
}