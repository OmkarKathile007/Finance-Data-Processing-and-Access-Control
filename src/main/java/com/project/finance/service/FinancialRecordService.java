package com.project.finance.service;


import com.project.finance.dto.FinancialRecordRequestDTO;
import com.project.finance.dto.FinancialRecordResponseDTO;
import com.project.finance.model.TransactionType;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FinancialRecordService {
    FinancialRecordResponseDTO createRecord(FinancialRecordRequestDTO requestDTO, Long userId);

    //    List<FinancialRecordResponseDTO> getAllRecords(Long userId);
    Map<String, BigDecimal> getDashboardSummary(Long userId);

    FinancialRecordResponseDTO updateRecord(Long id, FinancialRecordRequestDTO requestDTO, Long userId);

    void deleteRecord(Long id, Long userId);

    Page<FinancialRecordResponseDTO> getAllRecords(Long userId, TransactionType type, String category, LocalDate startDate, LocalDate endDate, int page, int size);

}