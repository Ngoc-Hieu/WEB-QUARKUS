package quarkus.haui.repository;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import quarkus.haui.model.transaction.Sale;

@ApplicationScoped
public class SaleRepository implements PanacheRepositoryBase<Sale, Integer> {

    public List<Sale> findByMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return list("saleDate >= ?1 AND saleDate <= ?2", start, end);
    }

    public List<Sale> findByYear(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return list("saleDate >= ?1 AND saleDate <= ?2", start, end);
    }

    public List<Sale> searchByKeyword(String keyword) {
        return list("LOWER(customerName) LIKE LOWER(?1)", "%" + keyword + "%");
    }

    public List<Sale> searchByDateRange(LocalDate from, LocalDate to) {
        return list("saleDate >= ?1 AND saleDate <= ?2", from, to);
    }

    @Transactional
    public void persistOrUpdate(Sale entity) {
        if (entity.getSaleId() == null) {
            persist(entity);
        } else {
            getEntityManager().merge(entity);
        }
    }
}
