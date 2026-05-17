package quarkus.haui.repository;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.model.master_data.DrugCategory;
import quarkus.haui.model.master_data.Supplier;

@ApplicationScoped
public class SupplierRepository implements PanacheRepositoryBase<Supplier, Integer> {
    public Boolean existsByName(String name) {
        return count("name", name) > 0;
    }

    public List<Supplier> findByStatusTrue() {
        return list("status = '1'");
    }

    public List<Supplier> findByNameContainingIgnoreCaseAndStatusTrue(String name) {
        return list("LOWER(supplierName) LIKE LOWER(?1) AND active = '1'", "%" + name + "%");
    }

    public List<Supplier> findByNameContainingIgnoreCase(String name) {
        return list("LOWER(supplierName) LIKE LOWER(?1)", "%" + name + "%");
    }

    public List<Supplier> findByKeyword(String keyword) {
        try {
            Integer id = Integer.parseInt(keyword);
            return find("supplierName like ?1 or supplierId = ?2", "%" + keyword + "%", id).list();
        } catch (NumberFormatException e) {
            return find("supplierName like ?1", "%" + keyword + "%").list();
        }
    }

    @Transactional
    public void persistOrUpdate(Supplier entity) {
        
        if (entity.getSupplierId() == null) {
            persist(entity);
        }
        
        else {
            getEntityManager().merge(entity);
        }
    }
}
