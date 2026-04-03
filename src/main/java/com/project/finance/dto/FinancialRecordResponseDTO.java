package com.project.finance.dto;


import com.project.finance.model.FinancialRecord;
import com.project.finance.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FinancialRecordResponseDTO {

    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String category;
    private LocalDate transactionDate;
    private String notes;

    public FinancialRecordResponseDTO() {
    }

g
    public FinancialRecordResponseDTO(FinancialRecord record) {
        this.id = record.getId();
        this.amount = record.getAmount();
        this.type = record.getType();
        this.category = record.getCategory();
        this.transactionDate = record.getTransactionDate();
        this.notes = record.getNotes();
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}