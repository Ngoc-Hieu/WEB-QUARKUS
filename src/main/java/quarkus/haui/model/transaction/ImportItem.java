package quarkus.haui.model.transaction;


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
import jakarta.persistence.Table;
import quarkus.haui.model.Relationship.Batch;
import quarkus.haui.model.Relationship.Medicine;

@Entity
@Table(name = "IMPORT_ITEMS")
public class ImportItem extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "import_item_id")
    private Integer importItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_id")
    public ImportReceipt importReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private Batch batch;

    private Integer quantity;
    @Column(name = "unit_cost")
    private Double unitCost;
    @Column(name = "exp_date")
    private LocalDate expDate;
    @Column(name = "line_amount")
    private Double lineAmount;

    public ImportItem() {
    }

    public ImportItem(Integer importItemId, ImportReceipt importReceipt, Medicine medicine, Batch batch,
            Integer quantity, Double unitCost, LocalDate expDate, Double lineAmount) {
        this.importItemId = importItemId;
        this.importReceipt = importReceipt;
        this.medicine = medicine;
        this.batch = batch;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.expDate = expDate;
        this.lineAmount = lineAmount;
    }

    public Integer getImportItemId() {
        return importItemId;
    }

    public void setImportItemId(Integer importItemId) {
        this.importItemId = importItemId;
    }

    public ImportReceipt getImportReceipt() {
        return importReceipt;
    }

    public void setImportReceipt(ImportReceipt importReceipt) {
        this.importReceipt = importReceipt;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public Batch getBatch() {
        return batch;
    }

    public void setBatch(Batch batch) {
        this.batch = batch;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(Double unitCost) {
        this.unitCost = unitCost;
    }

    public LocalDate getExpDate() {
        return expDate;
    }

    public void setExpDate(LocalDate expDate) {
        this.expDate = expDate;
    }

    public Double getLineAmount() {
        return lineAmount;
    }

    public void setLineAmount(Double lineAmount) {
        this.lineAmount = lineAmount;
    }

    
}
