package quarkus.haui.repository;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.transaction.Transactional;
import quarkus.haui.model.Relationship.Medicine;

@ApplicationScoped
public class MedicineRepository implements PanacheRepositoryBase<Medicine, Integer> {

    public Boolean existsByName(String name) {
        return count("name", name) > 0;
    }

    public List<Medicine> findByStatusTrue() {

        return list("status = true");
    }

    public List<Medicine> findByNameContainingIgnoreCaseAndStatusTrue(String name) {

        return list("LOWER(name) LIKE LOWER(?1) AND status = true", "%" + name + "%");
    }

    public List<Medicine> findByNameContainingIgnoreCase(String name) {

        return list("LOWER(name) LIKE LOWER(?1)", "%" + name + "%");
    }

    public List<Medicine> findByKeyword(String keyword) {
        try {
            Integer id = Integer.parseInt(keyword);

            return find("LOWER(name) LIKE LOWER(?1) OR LOWER(code) LIKE LOWER(?1) OR medicineId = ?2",
                    "%" + keyword + "%", id).list();

        } catch (NumberFormatException e) {

            return find("LOWER(name) LIKE LOWER(?1) OR LOWER(code) LIKE LOWER(?1)",
                    "%" + keyword + "%").list();
        }
    }

    public List<Medicine> listAllWithCategory() {
        return find("SELECT m FROM Medicine m LEFT JOIN FETCH m.category").list();
    }

    @Transactional
    public void persistOrUpdate(Medicine entity) {
        if (entity.getMedicineId() == null) {
            persist(entity);
        } else {
            getEntityManager().merge(entity);
        }
    }
}