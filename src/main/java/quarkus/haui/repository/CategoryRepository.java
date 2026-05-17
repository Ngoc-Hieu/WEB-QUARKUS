package quarkus.haui.repository;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.model.master_data.DrugCategory;

@ApplicationScoped
public class CategoryRepository implements PanacheRepositoryBase<DrugCategory, String> {

    public Boolean existsByName(String name) {
        return count("name", name) > 0;
    }

    public List<DrugCategory> findByStatusTrue() {
        return list("active = '1'");
    }

    public List<DrugCategory> findByNameContainingIgnoreCaseAndStatusTrue(String name) {
        return list("LOWER(name) LIKE LOWER(?1) AND active = '1'", "%" + name + "%");
    }

    public List<DrugCategory> findByNameContainingIgnoreCase(String name) {
        return list("LOWER(name) LIKE LOWER(?1)", "%" + name + "%");
    }

    public List<DrugCategory> findByKeyword(String keyword) {
        return find("name like ?1 or categoryId like ?1", "%" + keyword + "%").list();
    }

    @Transactional
    public void persistOrUpdate(DrugCategory entity) {
        if (findById(entity.getCategoryId()) == null) {
            persist(entity);
        } else {
            getEntityManager().merge(entity);
        }
    }
}