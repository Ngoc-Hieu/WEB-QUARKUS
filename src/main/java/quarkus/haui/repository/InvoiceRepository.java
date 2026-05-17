package quarkus.haui.repository;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import quarkus.haui.model.transaction.Invoice;

@ApplicationScoped
public class InvoiceRepository implements PanacheRepositoryBase<Invoice, Integer> {

    public List<Invoice> findByMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return list("invoiceDate >= ?1 AND invoiceDate <= ?2", start, end);
    }

    public List<Invoice> findByYear(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return list("invoiceDate >= ?1 AND invoiceDate <= ?2", start, end);
    }

    public List<Invoice> searchByKeyword(String keyword) {
        return list("LOWER(invoiceNo) LIKE LOWER(?1)", "%" + keyword + "%");
    }

    public List<Invoice> searchByDateRange(LocalDate from, LocalDate to) {
        return list("SELECT i FROM Invoice i LEFT JOIN FETCH i.employee LEFT JOIN FETCH i.customer "
                + "WHERE i.invoiceDate >= ?1 AND i.invoiceDate <= ?2 ORDER BY i.invoiceDate DESC", from, to);
    }

    public List<Invoice> findAllWithDetails() {
        return list("SELECT i FROM Invoice i LEFT JOIN FETCH i.employee LEFT JOIN FETCH i.customer ORDER BY i.invoiceDate DESC");
    }

    public Invoice findByInvoiceNo(String invoiceNo) {
        return find("invoiceNo", invoiceNo).firstResult();
    }

    @Transactional
    public void persistOrUpdate(Invoice entity) {
        if (entity.invoiceId == null) {
            persist(entity);
        } else {
            getEntityManager().merge(entity);
        }
    }
}
