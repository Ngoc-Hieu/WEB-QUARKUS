package quarkus.haui.model.transaction;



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
@Table(name = "INVOICE_ITEMS")
public class InvoiceItem extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_item_id")
    private Integer invoiceItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private Batch batch;

    private Integer quantity;
    @Column(name = "unit_price")
    private Double unitPrice;
    private Double discount;
    private Double vat;
    @Column(name = "line_total")
    private Double lineTotal;
    @Column(name = "expiry_used")
    private String expiryUsed;

    public InvoiceItem() {
    }

    public InvoiceItem(Integer invoiceItemId, Invoice invoice, Medicine medicine, Batch batch, Integer quantity,
            Double unitPrice, Double discount, Double vat, Double lineTotal, String expiryUsed) {
        this.invoiceItemId = invoiceItemId;
        this.invoice = invoice;
        this.medicine = medicine;
        this.batch = batch;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discount = discount;
        this.vat = vat;
        this.lineTotal = lineTotal;
        this.expiryUsed = expiryUsed;
    }

    public Integer getInvoiceItemId() {
        return invoiceItemId;
    }

    public void setInvoiceItemId(Integer invoiceItemId) {
        this.invoiceItemId = invoiceItemId;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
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

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getVat() {
        return vat;
    }

    public void setVat(Double vat) {
        this.vat = vat;
    }

    public Double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(Double lineTotal) {
        this.lineTotal = lineTotal;
    }

    public String getExpiryUsed() {
        return expiryUsed;
    }

    public void setExpiryUsed(String expiryUsed) {
        this.expiryUsed = expiryUsed;
    }

    
}
