package quarkus.haui.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import quarkus.haui.model.master_data.Role;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RoleRepository implements PanacheRepositoryBase<Role, Integer> {

    /** Lấy tất cả role đang active */
    public List<Role> findAllActive() {
        return list("isActive", true);
    }

    /** Tìm role theo tên */
    public Optional<Role> findByName(String name) {
        return find("name", name).firstResultOptional();
    }

    /** Tìm kiếm role theo keyword */
    public List<Role> searchRoles(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
        return list("LOWER(name) LIKE ?1 OR LOWER(displayName) LIKE ?1", like);
    }

    /** Kiểm tra tên role đã tồn tại chưa */
    public boolean existsByName(String name) {
        return count("name", name) > 0;
    }

    /** Kiểm tra tên role tồn tại (trừ roleId hiện tại) */
    public boolean existsByNameExcludeId(String name, Integer roleId) {
        return count("name = ?1 AND roleId != ?2", name, roleId) > 0;
    }
}