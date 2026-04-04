package com.project.finance.service;

import com.project.finance.dto.DashboardSummaryDTO;
import com.project.finance.dto.FinancialRecordRequestDTO;
import com.project.finance.dto.FinancialRecordResponseDTO;
import com.project.finance.model.FinancialRecord;
import com.project.finance.model.Role;
import com.project.finance.model.TransactionType;
import com.project.finance.model.User;
import com.project.finance.repository.FinancialRecordRepository;
import com.project.finance.repository.UserRepository;
import com.project.finance.service.impl.FinancialRecordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FinancialRecordServiceImplTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FinancialRecordServiceImpl recordService;

    private User adminUser;
    private User analystUser;
    private FinancialRecord sampleRecord;
    private FinancialRecordRequestDTO sampleRequest;

    @BeforeEach
    void setUp() {
        adminUser = new User("admin@example.com", "hashed", Role.ADMIN);
        adminUser.setId(1L);
        analystUser = new User("analyst@example.com", "hashed", Role.ANALYST);
        analystUser.setId(2L);

        sampleRecord = new FinancialRecord(
                new BigDecimal("500.00"),
                TransactionType.EXPENSE,
                "Travel",
                LocalDate.of(2026, 3, 15),
                "Flight ticket",
                adminUser
        );

        sampleRequest = new FinancialRecordRequestDTO();
        sampleRequest.setAmount(new BigDecimal("500.00"));
        sampleRequest.setType(TransactionType.EXPENSE);
        sampleRequest.setCategory("Travel");
        sampleRequest.setTransactionDate(LocalDate.of(2026, 3, 15));
        sampleRequest.setNotes("Flight ticket");
    }

    //  createRecord

    @Test
    void createRecord_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));
        when(recordRepository.save(any(FinancialRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        FinancialRecordResponseDTO response = recordService.createRecord(sampleRequest, 1L);

        // Assert
        assertEquals(new BigDecimal("500.00"), response.getAmount());
        assertEquals(TransactionType.EXPENSE, response.getType());
        assertEquals("Travel", response.getCategory());
        verify(recordRepository, times(1)).save(any(FinancialRecord.class));
    }

    @Test
    void createRecord_UserNotFound_ThrowsException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recordService.createRecord(sampleRequest, 99L));

        assertEquals("User not found", ex.getMessage());
        verify(recordRepository, never()).save(any(FinancialRecord.class));
    }

    // getAllRecords

    @Test
    void getAllRecords_AdminSeesAllRecords() {
        // Arrange: Admin should get null userId (sees all records)
        Page<FinancialRecord> mockPage = new PageImpl<>(List.of(sampleRecord));
        when(recordRepository.findFilteredRecords(
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(mockPage);

        // Act
        Page<FinancialRecordResponseDTO> result = recordService.getAllRecords(
                1L, Role.ADMIN, null, null, null, null, null, 0, 10);

        // Assert
        assertEquals(1, result.getTotalElements());
        // Verify null was passed as userId (global query)
        verify(recordRepository).findFilteredRecords(
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class));
    }

    @Test
    void getAllRecords_AnalystSeesAllRecords() {
        // Analyst also gets null userId in your current implementation
        Page<FinancialRecord> mockPage = new PageImpl<>(List.of(sampleRecord));
        when(recordRepository.findFilteredRecords(
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(mockPage);

        // Act
        Page<FinancialRecordResponseDTO> result = recordService.getAllRecords(
                2L, Role.ANALYST, null, null, null, null, null, 0, 10);

        // Assert
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getAllRecords_WithKeywordFilter() {
        // Arrange
        Page<FinancialRecord> mockPage = new PageImpl<>(List.of(sampleRecord));
        when(recordRepository.findFilteredRecords(
                isNull(), isNull(), isNull(), isNull(), isNull(), eq("Travel"), any(Pageable.class)))
                .thenReturn(mockPage);

        // Act
        Page<FinancialRecordResponseDTO> result = recordService.getAllRecords(
                1L, Role.ADMIN, null, null, null, null, "Travel", 0, 10);

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("Travel", result.getContent().get(0).getCategory());
    }

    // ─── getDashboardSummary

    @Test
    void getDashboardSummary_ReturnsCorrectTotals() {
        // Arrange
        when(recordRepository.calculateTotalByTypeAndUserId(TransactionType.INCOME, null))
                .thenReturn(new BigDecimal("3000.00"));
        when(recordRepository.calculateTotalByTypeAndUserId(TransactionType.EXPENSE, null))
                .thenReturn(new BigDecimal("1200.00"));
        when(recordRepository.findCategoryWiseTotals(any(), any()))
                .thenReturn(List.of());
        when(recordRepository.findMonthlyTrends(any()))
                .thenReturn(List.of());
        when(recordRepository.findWeeklyTrends(any()))
                .thenReturn(List.of());
        when(recordRepository.findTop5ByOrderByTransactionDateDesc())
                .thenReturn(List.of());

        // Act
        DashboardSummaryDTO summary = recordService.getDashboardSummary(1L, Role.ADMIN);

        // Assert
        assertEquals(new BigDecimal("3000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("1200.00"), summary.getTotalExpense());
        assertEquals(new BigDecimal("1800.00"), summary.getNetBalance());
    }

    @Test
    void getDashboardSummary_NetBalanceIsCorrect() {
        // Arrange: More expenses than income
        when(recordRepository.calculateTotalByTypeAndUserId(TransactionType.INCOME, null))
                .thenReturn(new BigDecimal("500.00"));
        when(recordRepository.calculateTotalByTypeAndUserId(TransactionType.EXPENSE, null))
                .thenReturn(new BigDecimal("800.00"));
        when(recordRepository.findCategoryWiseTotals(any(), any()))
                .thenReturn(List.of());
        when(recordRepository.findMonthlyTrends(any()))
                .thenReturn(List.of());
        when(recordRepository.findWeeklyTrends(any()))
                .thenReturn(List.of());
        when(recordRepository.findTop5ByOrderByTransactionDateDesc())
                .thenReturn(List.of());

        // Act
        DashboardSummaryDTO summary = recordService.getDashboardSummary(1L, Role.ADMIN);

        // Assert: Net balance should be negative
        assertEquals(new BigDecimal("-300.00"), summary.getNetBalance());
    }

    //  updateRecord

    @Test
    void updateRecord_Admin_CanUpdateAnyRecord() {
        // Arrange: Record belongs to analystUser, but admin is updating it
        sampleRecord.setUser(analystUser);
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));
        when(recordRepository.save(any(FinancialRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        sampleRequest.setCategory("Food");

        // Act
        FinancialRecordResponseDTO response =
                recordService.updateRecord(1L, sampleRequest, 1L, Role.ADMIN);

        // Assert: Admin can update records they don't own
        assertEquals("Food", response.getCategory());
        verify(recordRepository, times(1)).save(any(FinancialRecord.class));
    }

    @Test
    void updateRecord_NonAdmin_CannotUpdateOthersRecord() {
        // Arrange: Record belongs to adminUser (id=null in test),
        // analystUser (different object) tries to update it
        User anotherUser = new User("other@example.com", "hashed", Role.ANALYST);
        anotherUser.setId(99L);
        sampleRecord.setUser(anotherUser);

        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));

        // Act & Assert: analystUser's ID (2L) doesn't match record owner
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recordService.updateRecord(1L, sampleRequest, 2L, Role.ANALYST));

        assertEquals("You do not have permission to modify this record", ex.getMessage());
        verify(recordRepository, never()).save(any(FinancialRecord.class));
    }

    @Test
    void updateRecord_RecordNotFound_ThrowsException() {
        when(recordRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recordService.updateRecord(99L, sampleRequest, 1L, Role.ADMIN));

        assertEquals("Record not found", ex.getMessage());
    }

    //  deleteRecord

    @Test
    void deleteRecord_Admin_CanDeleteAnyRecord() {
        // Arrange: Record belongs to analyst, admin deletes it
        sampleRecord.setUser(analystUser);
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));

        // Act
        recordService.deleteRecord(1L, 1L, Role.ADMIN);

        // Assert: delete was called (soft delete via @SQLDelete)
        verify(recordRepository, times(1)).delete(sampleRecord);
    }

    @Test
    void deleteRecord_NonAdmin_CannotDeleteOthersRecord() {
        // Arrange: Record belongs to a different user
        User anotherUser = new User("other@example.com", "hashed", Role.ANALYST);
        anotherUser.setId(99L);
        sampleRecord.setUser(anotherUser);
        when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recordService.deleteRecord(1L, 2L, Role.ANALYST));

        assertEquals("You do not have permission to delete this record", ex.getMessage());
        verify(recordRepository, never()).delete(any(FinancialRecord.class));
    }

    @Test
    void deleteRecord_RecordNotFound_ThrowsException() {
        when(recordRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recordService.deleteRecord(99L, 1L, Role.ADMIN));

        assertEquals("Record not found", ex.getMessage());
        verify(recordRepository, never()).delete(any(FinancialRecord.class));
    }
}