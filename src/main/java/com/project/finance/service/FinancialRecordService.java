package com.project.finance.service;


import com.project.finance.dto.FinancialRecordRequestDTO;
import com.project.finance.dto.FinancialRecordResponseDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface FinancialRecordService {
    FinancialRecordResponseDTO createRecord(FinancialRecordRequestDTO requestDTO, Long userId);
    List<FinancialRecordResponseDTO> getAllRecords(Long userId);
    Map<String, BigDecimal> getDashboardSummary(Long userId);
}