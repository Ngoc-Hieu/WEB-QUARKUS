package quarkus.haui.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jboss.resteasy.reactive.RestForm;

public class InventoryDto {

    @NotNull(message = "Vui lòng chọn thuốc để nhập kho")
    @RestForm("medicineId")
    private Integer medicineId;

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

   
    public InventoryDto() {
    }

    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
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