package quarkus.haui.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import quarkus.haui.model.master_data.User;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, Integer> {

    
    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public List<User> searchUsers(String keyword, int page, int size) {
        String like = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
        return find("LOWER(email) LIKE ?1 OR LOWER(phone) LIKE ?1 OR LOWER(fullName) LIKE ?1", like)
                .page(page, size)
                .list();
    }

   
    public long countByKeyword(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword.toLowerCase()) + "%";
        return count("LOWER(email) LIKE ?1 OR LOWER(phone) LIKE ?1 OR LOWER(fullName) LIKE ?1", like);
    }

    public List<User> findByRole(String role) {
        return list("role", role);
    }

   
    public List<User> findByRoleId(Integer roleId) {
        return list("roleEntity.roleId", roleId);
    }

    
    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }

    public boolean existsByEmailExcludeId(String email, Integer userId) {
        return count("email = ?1 AND userId != ?2", email, userId) > 0;
    }

    public long countActive() {
        return count("isActive", true);
    }
}