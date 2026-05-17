package quarkus.haui.model.Relationship;

import java.math.BigDecimal;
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
import quarkus.haui.model.master_data.DrugCategory;

@Entity
@Table(name = "MEDICINES")
public class Medicine extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medicine_id")
    private Integer medicineId;

    // Quan hệ ManyToOne với bảng DRUG_CATEGORIES
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private DrugCategory category;

    @Column(name = "code", unique = true)
    private String code;
    @Column(name = "name")
    private String name;

    @Column(name = "form")
    private String form;

    @Column(name = "producer")
    private String producer;

    @Column(name = "sell_price")
    private BigDecimal sellPrice;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "status")
    private Boolean status = Boolean.TRUE;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "image")
    private String image;

    public Medicine() {
    }

    public Medicine(Integer medicineId, DrugCategory category, String code, String name, String form, String producer,
            BigDecimal sellPrice, LocalDate expiryDate, Boolean status, LocalDate createdAt, String image) {
        this.medicineId = medicineId;
        this.category = category;
        this.code = code;
        this.name = name;
        this.form = form;
        this.producer = producer;
        this.sellPrice = sellPrice;
        this.expiryDate = expiryDate;
        this.status = status;
        this.createdAt = createdAt;
        this.image = image;
    }

    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
    }

    public DrugCategory getCategory() {
        return category;
    }

    public void setCategory(DrugCategory category) {
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

}