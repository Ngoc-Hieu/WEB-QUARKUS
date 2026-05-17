package quarkus.haui.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.RoleDto;
import quarkus.haui.model.master_data.Role;
import quarkus.haui.repository.RoleRepository;
import quarkus.haui.repository.UserRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class RoleService {

    @Inject
    RoleRepository roleRepository;

    @Inject
    UserRepository userRepository;

    /** Lấy tất cả roles */
    public List<Role> listAll() {
        return roleRepository.listAll();
    }

    /** Lấy roles đang active */
    public List<Role> listActive() {
        return roleRepository.findAllActive();
    }

    /** Tìm role theo ID */
    public Optional<Role> findById(Integer id) {
        return Optional.ofNullable(roleRepository.findById(id));
    }

    /** Tìm kiếm role */
    public List<Role> search(String keyword) {
        return roleRepository.searchRoles(keyword);
    }

    /** Validate form role */
    public Map<String, String> validate(RoleDto dto) {
        Map<String, String> errors = new HashMap<>();

        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            errors.put("name", "Tên role không được để trống");
        } else {
            String normalizedName = dto.getName().trim().toUpperCase();
            if (!normalizedName.matches("[A-Z_]+")) {
                errors.put("name", "Tên role chỉ được chứa chữ hoa và dấu gạch dưới (VD: ADMIN, PHARMACIST)");
            } else {
                boolean dupName = (dto.getRoleId() == null)
                        ? roleRepository.existsByName(normalizedName)
                        : roleRepository.existsByNameExcludeId(normalizedName, dto.getRoleId());
                if (dupName)
                    errors.put("name", "Tên role đã tồn tại");
            }
        }

        if (dto.getDisplayName() == null || dto.getDisplayName().trim().isEmpty()) {
            errors.put("displayName", "Tên hiển thị không được để trống");
        }

        return errors;
    }

    /** Tạo role mới */
    @Transactional
    public Role create(RoleDto dto) {
        Role role = new Role();
        String newName = dto.getName().trim().toUpperCase();
        role.setName(newName);
        role.setDisplayName(dto.getDisplayName().trim());
        role.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        role.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        role.setCreatedAt(LocalDate.now());
        role.setUpdatedAt(LocalDate.now());
        roleRepository.persist(role);
        return role;
    }

    /** Cập nhật role */
    @Transactional
    public Role update(RoleDto dto) {
        Role role = roleRepository.findById(dto.getRoleId());
        if (role == null)
            throw new IllegalArgumentException("Không tìm thấy vai trò");

        String newName = dto.getName().trim().toUpperCase();
        role.setName(newName);
        role.setDisplayName(dto.getDisplayName().trim());
        role.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        role.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : role.getIsActive());
        role.setUpdatedAt(LocalDate.now());
        roleRepository.persist(role);

        // Đồng bộ trường role String trong USERS để JDBC Security không bị lệch dữ liệu
        userRepository.findByRoleId(role.getRoleId()).forEach(user -> {
            user.setRole(newName);
            user.setUpdatedAt(LocalDate.now());
        });

        return role;
    }

    /** Kích hoạt / Vô hiệu hóa role */
    @Transactional
    public void toggleActive(Integer roleId) {
        Role role = roleRepository.findById(roleId);
        if (role == null)
            throw new IllegalArgumentException("Không tìm thấy vai trò");
        role.setIsActive(!Boolean.TRUE.equals(role.getIsActive()));
        role.setUpdatedAt(LocalDate.now());
        roleRepository.persist(role);
    }

    /** Xoá role (chỉ xoá được nếu không có user nào đang dùng) */
    @Transactional
    public void delete(Integer roleId) {
        long userCount = userRepository.count("roleEntity.roleId", roleId);
        if (userCount > 0) {
            throw new IllegalStateException(
                    "Không thể xoá vai trò này vì đang có " + userCount + " tài khoản sử dụng");
        }
        roleRepository.deleteById(roleId);
    }

    /** Đếm số user theo từng role */
    public Map<Integer, Long> getUserCountByRole() {
        Map<Integer, Long> map = new HashMap<>();
        for (Role r : roleRepository.listAll()) {
            long cnt = userRepository.count("roleEntity.roleId", r.getRoleId());
            map.put(r.getRoleId(), cnt);
        }
        return map;
    }
}