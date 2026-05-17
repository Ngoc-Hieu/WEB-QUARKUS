package quarkus.haui.repository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ApplicationPath;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.model.master_data.DrugCategory;

@ApplicationScoped
public class InventoryRepository implements PanacheRepositoryBase<Inventory, Integer> {
    public Inventory findByMedicineId(Integer medicineId) {
        return find("medicine.medicineId", medicineId).firstResult();
    }

    public java.util.List<Inventory> findLowStock() {
        return list("quantity < minThreshold");
    }

    public void updateQuantity(Integer medicineId, Integer newQuantity) {
        update("quantity = ?1, lastUpdated = current_date() where medicine.medicineId = ?2",
                newQuantity, medicineId);
    }

    public List<Inventory> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }

        String pattern = "%" + keyword.trim() + "%";

        
        return find("medicine.name LIKE ?1 OR " +
                "medicine.code LIKE ?1 OR " +
                "CAST(inventoryId AS string) LIKE ?1 OR " +
                "CAST(quantity AS string) LIKE ?1 OR " +
                "CAST(lastUpdated AS string) LIKE ?1",
                pattern).list();
    }

    public List<Inventory> searchInventory(String keyword, Integer minQty, Integer maxQty) {
        StringBuilder query = new StringBuilder("SELECT i FROM Inventory i WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            query.append(" AND (i.medicine.name LIKE :keyword OR i.medicine.code LIKE :keyword)");
            params.put("keyword", "%" + keyword + "%");
        }

        if (minQty != null) {
            query.append(" AND i.quantity >= :minQty");
            params.put("minQty", minQty);
        }

        if (maxQty != null) {
            query.append(" AND i.quantity <= :maxQty");
            params.put("maxQty", maxQty);
        }

        query.append(" ORDER BY i.lastUpdated DESC");
        return list(query.toString(), params);
    }

    @Transactional
    public void persistOrUpdate(Inventory entity) {
        if (entity.getInventoryId() == null) {
            persist(entity);
        } else {
            getEntityManager().merge(entity);
        }
    }
}
