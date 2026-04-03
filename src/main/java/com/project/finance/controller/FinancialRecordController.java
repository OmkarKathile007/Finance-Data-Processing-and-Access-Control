package com.project.finance.controller;



import com.project.finance.dto.DashboardSummaryDTO;
import com.project.finance.dto.FinancialRecordRequestDTO;
import com.project.finance.dto.FinancialRecordResponseDTO;
import com.project.finance.model.TransactionType;
import com.project.finance.security.CustomUserDetails;
import com.project.finance.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
//import io.swagger.v3.oas.annotations.Parameter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    public FinancialRecordController(FinancialRecordService recordService) {
        this.recordService = recordService;
    }

    // Only Admin can create records
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FinancialRecordResponseDTO> createRecord(
            @Valid @RequestBody FinancialRecordRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        FinancialRecordResponseDTO response = recordService.createRecord(requestDTO, userDetails.getUser().getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


//    @GetMapping
//    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
//    public ResponseEntity<List<FinancialRecordResponseDTO>> getAllRecords(
//            @AuthenticationPrincipal CustomUserDetails userDetails) {
//
//        List<FinancialRecordResponseDTO> records = recordService.getAllRecords(userDetails.getUser().getId());
//        return ResponseEntity.ok(records);
//    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<Page<FinancialRecordResponseDTO>> getAllRecords(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
             @AuthenticationPrincipal CustomUserDetails userDetails) {

        Page<FinancialRecordResponseDTO> records = recordService.getAllRecords(
                userDetails.getUser().getId(), userDetails.getUser().getRole(), type, category, startDate, endDate, keyword, page, size);

        return ResponseEntity.ok(records);
    }

    // Everyone (Viewer, Analyst, Admin) can view the summary dashboard
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    public ResponseEntity<DashboardSummaryDTO> getDashboardSummary(
             @AuthenticationPrincipal CustomUserDetails userDetails) {

        DashboardSummaryDTO summary = recordService.getDashboardSummary(
                userDetails.getUser().getId(), userDetails.getUser().getRole());

        return ResponseEntity.ok(summary);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FinancialRecordResponseDTO> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecordRequestDTO requestDTO,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        FinancialRecordResponseDTO response = recordService.updateRecord(
                id, requestDTO, userDetails.getUser().getId(), userDetails.getUser().getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        recordService.deleteRecord(id, userDetails.getUser().getId(), userDetails.getUser().getRole());
        return ResponseEntity.noContent().build();
    }





}