package com.project.finance.dto;


import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardSummaryDTO {
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;
    private Map<String, BigDecimal> expenseByCategory;

    private Map<String, BigDecimal> monthlyTrends;
    private Map<String, BigDecimal> weeklyTrends;
    private List<FinancialRecordResponseDTO> recentActivity;

    public DashboardSummaryDTO() {
    }

    public DashboardSummaryDTO(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal netBalance, Map<String, BigDecimal> expenseByCategory,
                               Map<String, BigDecimal> monthlyTrends,
                               Map<String, BigDecimal> weeklyTrends, List<FinancialRecordResponseDTO> recentActivity) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.netBalance = netBalance;
        this.expenseByCategory = expenseByCategory;
        this.monthlyTrends = monthlyTrends;
        this.weeklyTrends = weeklyTrends;
        this.recentActivity = recentActivity;
    }

    public BigDecimal getTotalIncome() { return totalIncome; }
    public void setTotalIncome(BigDecimal totalIncome) { this.totalIncome = totalIncome; }

    public BigDecimal getTotalExpense() { return totalExpense; }
    public void setTotalExpense(BigDecimal totalExpense) { this.totalExpense = totalExpense; }

    public BigDecimal getNetBalance() { return netBalance; }
    public void setNetBalance(BigDecimal netBalance) { this.netBalance = netBalance; }

    public Map<String, BigDecimal> getExpenseByCategory() { return expenseByCategory; }
    public void setExpenseByCategory(Map<String, BigDecimal> expenseByCategory) { this.expenseByCategory = expenseByCategory; }

    public Map<String, BigDecimal> getMonthlyTrends() { return monthlyTrends; }
    public void setMonthlyTrends(Map<String, BigDecimal> monthlyTrends) { this.monthlyTrends = monthlyTrends; }
    public Map<String, BigDecimal> getWeeklyTrends() { return weeklyTrends; }
    public void setWeeklyTrends(Map<String, BigDecimal> weeklyTrends) { this.weeklyTrends = weeklyTrends; }
    public List<FinancialRecordResponseDTO> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<FinancialRecordResponseDTO> recentActivity) { this.recentActivity = recentActivity; }
}