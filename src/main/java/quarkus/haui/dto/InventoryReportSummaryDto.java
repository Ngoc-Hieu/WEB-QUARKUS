package quarkus.haui.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class InventoryReportSummaryDto {

    // ---- Tổng quan ----
    private long totalItems;
    private long lowStockCount;
    private long excessStockCount;
    private long expiringCount;
    private long expiredCount;
    private BigDecimal totalInventoryValue;

    // ---- Danh sách chi tiết ----
    private List<InventoryReportDto> items;

    // ---- Bộ lọc hiện tại ----
    private String keyword;
    private String stockFilter;
    private String expiryFilter;
    private Integer alertDays;
    private LocalDate reportDate;
    private long totalExpiryWarning;
   
    public InventoryReportSummaryDto() {
    }
    public long getTotalItems() {
        return totalItems;
    }
    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }
    public long getLowStockCount() {
        return lowStockCount;
    }
    public void setLowStockCount(long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }
    public long getExcessStockCount() {
        return excessStockCount;
    }
    public void setExcessStockCount(long excessStockCount) {
        this.excessStockCount = excessStockCount;
    }
    public long getExpiringCount() {
        return expiringCount;
    }
    public void setExpiringCount(long expiringCount) {
        this.expiringCount = expiringCount;
    }
    public long getExpiredCount() {
        return expiredCount;
    }
    public void setExpiredCount(long expiredCount) {
        this.expiredCount = expiredCount;
    }
    public BigDecimal getTotalInventoryValue() {
        return totalInventoryValue;
    }
    public void setTotalInventoryValue(BigDecimal totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }
    public List<InventoryReportDto> getItems() {
        return items;
    }
    public void setItems(List<InventoryReportDto> items) {
        this.items = items;
    }
    public String getKeyword() {
        return keyword;
    }
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    public String getStockFilter() {
        return stockFilter;
    }
    public void setStockFilter(String stockFilter) {
        this.stockFilter = stockFilter;
    }
    public String getExpiryFilter() {
        return expiryFilter;
    }
    public void setExpiryFilter(String expiryFilter) {
        this.expiryFilter = expiryFilter;
    }
    public Integer getAlertDays() {
        return alertDays;
    }
    public void setAlertDays(Integer alertDays) {
        this.alertDays = alertDays;
    }
    public LocalDate getReportDate() {
        return reportDate;
    }
    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }
    public long getTotalExpiryWarning() {
        return totalExpiryWarning;
    }
    public void setTotalExpiryWarning(long totalExpiryWarning) {
        this.totalExpiryWarning = totalExpiryWarning;
    }

    
}