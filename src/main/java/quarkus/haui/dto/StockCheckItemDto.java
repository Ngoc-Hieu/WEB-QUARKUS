package quarkus.haui.dto;

import jakarta.ws.rs.FormParam;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


public class StockCheckItemDto {

    @FormParam("inventoryId")
    @NotNull(message = "Không tìm thấy bản ghi tồn kho")
    private Integer inventoryId;

    @FormParam("medicineId")
    @NotNull(message = "Không tìm thấy thuốc")
    private Integer medicineId;

    @FormParam("systemQty")
    private Integer systemQty; 

    @FormParam("actualQty")
    @NotNull(message = "Vui lòng nhập số lượng thực tế")
    @Min(value = 0, message = "Số lượng thực tế không được âm")
    private Integer actualQty; 

    @FormParam("note")
    private String note;

 
    public StockCheckItemDto() {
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

    public Integer getSystemQty() {
        return systemQty;
    }

    public void setSystemQty(Integer systemQty) {
        this.systemQty = systemQty;
    }

    public Integer getActualQty() {
        return actualQty;
    }

    public void setActualQty(Integer actualQty) {
        this.actualQty = actualQty;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    /** Tính chênh lệch: actualQty - systemQty */
    public int getDiff() {
        if (actualQty == null || systemQty == null)
            return 0;
        return actualQty - systemQty;
    }
}