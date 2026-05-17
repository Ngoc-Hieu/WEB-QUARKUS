package quarkus.haui.model.Relationship;

import java.time.LocalDate;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import quarkus.haui.model.master_data.User;

@Entity
@Table(name = "INVENTORY")
public class Inventory extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Integer inventoryId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", unique = true)
    private Medicine medicine;

    @Column(name = "quantity")
    private Integer quantity;
    
    @Column(name = "min_threshold")
    private Integer minThreshold;
    @Column(name = "max_threshold")
    private Integer maxThreshold;
    @Column(name = "last_updated")
    private LocalDate lastUpdated;
    @Column(name = "remark")
    private String remark;

    public Inventory() {
    }

    public Inventory(Integer inventoryId, Medicine medicine, Integer quantity, Integer minThreshold,
            Integer maxThreshold, LocalDate lastUpdated, String remark) {
        this.inventoryId = inventoryId;
        this.medicine = medicine;
        this.quantity = quantity;
        this.minThreshold = minThreshold;
        this.maxThreshold = maxThreshold;
        this.lastUpdated = lastUpdated;
        this.remark = remark;
    }

    public Integer getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(Integer inventoryId) {
        this.inventoryId = inventoryId;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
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

}
