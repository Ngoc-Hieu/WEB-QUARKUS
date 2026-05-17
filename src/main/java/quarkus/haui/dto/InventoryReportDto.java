package quarkus.haui.dto;

import java.math.BigDecimal;
import java.time.LocalDate;


public class InventoryReportDto {

    private Integer inventoryId;
    private Integer medicineId;
    private String medicineCode;
    private String medicineName;
    private String medicineForm;
    private String categoryName;
    private String producer;

    // Tồn kho
    private Integer quantity;
    private Integer minThreshold;
    private Integer maxThreshold;
    private LocalDate lastUpdated;
    private String remark;

    // Giá
    private BigDecimal sellPrice;

    // Tình trạng hết hạn
    private LocalDate expiryDate;
    private Long daysUntilExpiry; 

    
    private String stockStatus; 
    private String expiryStatus;

    // Tổng giá trị tồn kho
    private BigDecimal totalValue; 

    
    private Integer stockPercent;
    private Long expiredDays;
    private String shortRemark;

  
    public InventoryReportDto() {
    }

    public Integer getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(Integer inventoryId) {
        this.inventoryId = inventoryId;
    }

    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineCode() {
        return medicineCode;
    }

    public void setMedicineCode(String medicineCode) {
        this.medicineCode = medicineCode;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getMedicineForm() {
        return medicineForm;
    }

    public void setMedicineForm(String medicineForm) {
        this.medicineForm = medicineForm;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getProducer() {
        return producer;
    }

    public void setProducer(String producer) {
        this.producer = producer;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getMinThreshold() {
        return minThreshold;
    }

    public void setMinThreshold(Integer minThreshold) {
        this.minThreshold = minThreshold;
    }

    public Integer getMaxThreshold() {
        return maxThreshold;
    }

    public void setMaxThreshold(Integer maxThreshold) {
        this.maxThreshold = maxThreshold;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public BigDecimal getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(BigDecimal sellPrice) {
        this.sellPrice = sellPrice;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Long getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public void setDaysUntilExpiry(Long daysUntilExpiry) {
        this.daysUntilExpiry = daysUntilExpiry;
    }

    public String getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }

    public String getExpiryStatus() {
        return expiryStatus;
    }

    public void setExpiryStatus(String expiryStatus) {
        this.expiryStatus = expiryStatus;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public Integer getStockPercent() {
        return stockPercent;
    }

    public void setStockPercent(Integer stockPercent) {
        this.stockPercent = stockPercent;
    }

    public Long getExpiredDays() {
        return expiredDays;
    }

    public void setExpiredDays(Long expiredDays) {
        this.expiredDays = expiredDays;
    }

    public String getShortRemark() {
        return shortRemark;
    }

    public void setShortRemark(String shortRemark) {
        this.shortRemark = shortRemark;
    }

    
}