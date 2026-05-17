package quarkus.haui.repository;

import java.time.LocalDate;
import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import quarkus.haui.model.Relationship.Inventory;

@ApplicationScoped
public class InventoryReportRepository implements PanacheRepositoryBase<Inventory, Integer> {

    public List<Inventory> findAllWithMedicine() {
        return list(
                "SELECT i FROM Inventory i " +
                        "JOIN FETCH i.medicine m " +
                        "JOIN FETCH m.category " +
                        "ORDER BY m.name ASC");
    }

    public List<Inventory> findLowStock() {
        return list(
                "SELECT i FROM Inventory i " +
                        "JOIN FETCH i.medicine m " +
                        "JOIN FETCH m.category " +
                        "WHERE i.quantity < i.minThreshold " +
                        "ORDER BY i.quantity ASC");
    }

    public List<Inventory> findExcessStock() {
        return list(
                "SELECT i FROM Inventory i " +
                        "JOIN FETCH i.medicine m " +
                        "JOIN FETCH m.category " +
                        "WHERE i.maxThreshold IS NOT NULL AND i.quantity > i.maxThreshold " +
                        "ORDER BY i.quantity DESC");
    }

    public List<Inventory> findExpiringSoon(LocalDate today, LocalDate alertDate) {
        return list(
                "SELECT i FROM Inventory i " +
                        "JOIN FETCH i.medicine m " +
                        "JOIN FETCH m.category " +
                        "WHERE m.expiryDate >= :today AND m.expiryDate <= :alertDate " +
                        "ORDER BY m.expiryDate ASC",
                io.quarkus.panache.common.Parameters.with("today", today).and("alertDate", alertDate));
    }

    public List<Inventory> findExpired(LocalDate today) {
        return list(
                "SELECT i FROM Inventory i " +
                        "JOIN FETCH i.medicine m " +
                        "JOIN FETCH m.category " +
                        "WHERE m.expiryDate < :today " +
                        "ORDER BY m.expiryDate ASC",
                io.quarkus.panache.common.Parameters.with("today", today));
    }

    public List<Inventory> search(String keyword, String stockFilter,
            String expiryFilter, LocalDate today, LocalDate alertDate) {

        StringBuilder q = new StringBuilder(
                "SELECT i FROM Inventory i " +
                        "JOIN FETCH i.medicine m " +
                        "JOIN FETCH m.category c " +
                        "WHERE 1=1 ");
        java.util.Map<String, Object> params = new java.util.HashMap<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            q.append("AND (LOWER(m.name) LIKE :kw OR LOWER(m.code) LIKE :kw) ");
            params.put("kw", "%" + keyword.trim().toLowerCase() + "%");
        }

        if ("low".equalsIgnoreCase(stockFilter)) {
            q.append("AND i.quantity < i.minThreshold ");
        } else if ("excess".equalsIgnoreCase(stockFilter)) {
            q.append("AND i.maxThreshold IS NOT NULL AND i.quantity > i.maxThreshold ");
        } else if ("ok".equalsIgnoreCase(stockFilter)) {
            q.append("AND i.quantity >= i.minThreshold AND (i.maxThreshold IS NULL OR i.quantity <= i.maxThreshold) ");
        }

        if ("expired".equalsIgnoreCase(expiryFilter)) {
            q.append("AND m.expiryDate < :today ");
            params.put("today", today);
        } else if ("expiring".equalsIgnoreCase(expiryFilter)) {
            q.append("AND m.expiryDate >= :today AND m.expiryDate <= :alertDate ");
            params.put("today", today);
            params.put("alertDate", alertDate);
        } else if ("ok".equalsIgnoreCase(expiryFilter)) {
            q.append("AND m.expiryDate > :alertDate ");
            params.put("alertDate", alertDate);
        }

        q.append("ORDER BY m.name ASC");
        return list(q.toString(), params);
    }
}