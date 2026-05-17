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
import quarkus.haui.model.Relationship.Employee;
import quarkus.haui.model.master_data.Customer;

@Entity
@Table(name = "INVOICES")
public class Invoice extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    public Integer invoiceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    public Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    public Customer customer;

    @Column(name = "invoice_no")
    public String invoiceNo;
    @Column(name = "invoice_date")
    public LocalDate invoiceDate;
    @Column(name = "payment_method")
    public String paymentMethod;
    @Column(name = "payment_status")
    public String paymentStatus;
    @Column(name = "sub_total")
    public Double subTotal;
    @Column(name = "discount_total")
    public Double discountTotal;
    @Column(name = "tax_total")
    public Double taxTotal;
    @Column(name = "created_at")
    public LocalDate createdAt;
    @Column(name = "updated_at")
    public LocalDate updatedAt;

    public Invoice() {
    }

    public Invoice(Integer invoiceId, Employee employee, Customer customer, String invoiceNo, LocalDate invoiceDate,
            String paymentMethod, String paymentStatus, Double subTotal, Double discountTotal, Double taxTotal,
            LocalDate createdAt, LocalDate updatedAt) {
        this.invoiceId = invoiceId;
        this.employee = employee;
        this.customer = customer;
        this.invoiceNo = invoiceNo;
        this.invoiceDate = invoiceDate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.subTotal = subTotal;
        this.discountTotal = discountTotal;
        this.taxTotal = taxTotal;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Integer getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Integer invoiceId) {
        this.invoiceId = invoiceId;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Double getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(Double subTotal) {
        this.subTotal = subTotal;
    }

    public Double getDiscountTotal() {
        return discountTotal;
    }

    public void setDiscountTotal(Double discountTotal) {
        this.discountTotal = discountTotal;
    }

    public Double getTaxTotal() {
        return taxTotal;
    }

    public void setTaxTotal(Double taxTotal) {
        this.taxTotal = taxTotal;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }

    
}
