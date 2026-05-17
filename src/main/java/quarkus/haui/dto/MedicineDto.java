package quarkus.haui.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.jboss.resteasy.reactive.RestForm;

public class MedicineDto {

    @NotBlank(message = "Tên thuốc không được để trống")
    @Size(min = 2, max = 255, message = "Tên thuốc phải từ 2 đến 255 ký tự")
    @RestForm("name")
    private String name;

    @NotBlank(message = "Mã thuốc không được để trống")
    @Size(min = 3, max = 50, message = "Mã thuốc phải từ 3 đến 50 ký tự")
    @RestForm("code")
    private String code;

    @NotNull(message = "Vui lòng chọn danh mục thuốc")
    @RestForm("categoryId")
    private String categoryId;

    @NotBlank(message = "Dạng bào chế không được để trống")
    @RestForm("form")
    private String form;

    @RestForm("producer")
    private String producer;

    @NotNull(message = "Giá bán không được để trống")
    @Positive(message = "Giá bán phải lớn hơn 0")
    @RestForm("sellPrice")
    private BigDecimal sellPrice;

    @NotNull(message = "Hạn sử dụng không được để trống")
    @Future(message = "Hạn sử dụng phải là một ngày trong tương lai")
    @RestForm("expiryDate")
    private LocalDate expiryDate;

    @RestForm("status")
    private Boolean status = true;

    // --- THÔNG TIN KHO (INVENTORY) ---

    @NotNull(message = "Số lượng nhập kho không được để trống")
    @Min(value = 0, message = "Số lượng không được nhỏ hơn 0")
    @RestForm("quantity")
    private Integer quantity = 0;

    @Min(value = 0, message = "Ngưỡng tối thiểu không được nhỏ hơn 0")
    @RestForm("minThreshold")
    private Integer minThreshold = 10;

    @Min(value = 1, message = "Ngưỡng tối đa phải ít nhất là 1")
    @RestForm("maxThreshold")
    private Integer maxThreshold = 1000;

    @Size(max = 500, message = "Ghi chú không được vượt quá 500 ký tự")
    @RestForm("remark")
    private String remark;

    public MedicineDto() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public String getProducer() {
        return producer;
    }

    public void setProducer(String producer) {
        this.producer = producer;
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

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}