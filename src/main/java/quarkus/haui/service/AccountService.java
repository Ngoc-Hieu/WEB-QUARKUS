package quarkus.haui.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.AccountDto;
import quarkus.haui.model.master_data.Role;
import quarkus.haui.model.master_data.User;
import quarkus.haui.repository.RoleRepository;
import quarkus.haui.repository.UserRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class AccountService {

    @Inject
    UserRepository userRepository;

    @Inject
    RoleRepository roleRepository;

    
    private static final String DEFAULT_ROLE_NAME = "PHARMACIST";

  
    public List<User> listAll() {
        return userRepository.listAll();
    }

    public List<User> search(String keyword, int page, int size) {
        return userRepository.searchUsers(keyword, page, size);
    }

    public long countSearch(String keyword) {
        return userRepository.countByKeyword(keyword);
    }

    public Optional<User> findById(Integer id) {
        return Optional.ofNullable(userRepository.findById(id));
    }

    public Map<String, String> validateRegister(AccountDto dto) {
        Map<String, String> errors = new HashMap<>();

        // Họ tên
        if (dto.getFullName() == null || dto.getFullName().trim().isEmpty()) {
            errors.put("fullName", "Họ tên không được để trống");
        }

        // Email
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            errors.put("email", "Email không được để trống");
        } else if (!dto.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.put("email", "Email không hợp lệ");
        } else if (userRepository.existsByEmail(dto.getEmail().trim())) {
            errors.put("email", "Email đã được sử dụng, vui lòng chọn email khác");
        }

        // Số điện thoại (tuỳ chọn, nhưng nếu nhập phải đúng định dạng VN)
        if (dto.getPhone() != null && !dto.getPhone().trim().isEmpty()) {
            if (!dto.getPhone().trim().matches("^(0|\\+84)[0-9]{9}$")) {
                errors.put("phone", "Số điện thoại không hợp lệ (vd: 0912345678)");
            }
        }

        // Mật khẩu
        if (dto.getPassword() == null || dto.getPassword().trim().length() < 6) {
            errors.put("password", "Mật khẩu phải có ít nhất 6 ký tự");
        }

        // Xác nhận mật khẩu
        if (dto.getConfirmPassword() == null || !dto.getConfirmPassword().equals(dto.getPassword())) {
            errors.put("confirmPassword", "Xác nhận mật khẩu không khớp");
        }

        return errors;
    }

    
    @Transactional
    public User register(AccountDto dto) {
        // Lấy role Dược sỹ từ DB
        Role pharmacistRole = roleRepository.findByName(DEFAULT_ROLE_NAME)
                .orElseThrow(() -> new IllegalStateException(
                        "Không tìm thấy vai trò Dược sỹ trong hệ thống. Vui lòng liên hệ quản trị viên."));

        User user = new User();
        user.setEmail(dto.getEmail().trim().toLowerCase());
        user.setPassword(dto.getPassword());
        user.setFullName(dto.getFullName() != null ? dto.getFullName().trim() : null);
        user.setPhone(dto.getPhone() != null && !dto.getPhone().trim().isEmpty()
                ? dto.getPhone().trim()
                : null);
        user.setRole(pharmacistRole.getName()); // cho Quarkus JDBC Security
        user.setRoleEntity(pharmacistRole); // cho giao diện admin
        user.setIsActive(true); // mặc định kích hoạt ngay
        user.setCreatedAt(LocalDate.now());
        user.setUpdatedAt(LocalDate.now());

        userRepository.persist(user);
        return user;
    }

    public Map<String, String> validateCreate(AccountDto dto) {
        Map<String, String> errors = new HashMap<>();

        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            errors.put("email", "Email không được để trống");
        } else if (!dto.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.put("email", "Email không hợp lệ");
        } else if (userRepository.existsByEmail(dto.getEmail().trim())) {
            errors.put("email", "Email đã tồn tại trong hệ thống");
        }

        if (dto.getPassword() == null || dto.getPassword().trim().length() < 6) {
            errors.put("password", "Mật khẩu phải có ít nhất 6 ký tự");
        }

        if (dto.getConfirmPassword() == null || !dto.getConfirmPassword().equals(dto.getPassword())) {
            errors.put("confirmPassword", "Xác nhận mật khẩu không khớp");
        }

        if (dto.getRoleId() == null) {
            errors.put("roleId", "Vui lòng chọn vai trò");
        }

        return errors;
    }

   
    public Map<String, String> validateUpdate(AccountDto dto) {
        Map<String, String> errors = new HashMap<>();

        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            errors.put("email", "Email không được để trống");
        } else if (!dto.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.put("email", "Email không hợp lệ");
        } else if (userRepository.existsByEmailExcludeId(dto.getEmail().trim(), dto.getUserId())) {
            errors.put("email", "Email đã được sử dụng bởi tài khoản khác");
        }

        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            if (dto.getPassword().trim().length() < 6) {
                errors.put("password", "Mật khẩu phải có ít nhất 6 ký tự");
            } else if (!dto.getPassword().equals(dto.getConfirmPassword())) {
                errors.put("confirmPassword", "Xác nhận mật khẩu không khớp");
            }
        }

        if (dto.getRoleId() == null) {
            errors.put("roleId", "Vui lòng chọn vai trò");
        }

        return errors;
    }

   
    @Transactional
    public User create(AccountDto dto) {
        Role role = roleRepository.findById(dto.getRoleId());
        if (role == null)
            throw new IllegalArgumentException("Không tìm thấy vai trò");

        User user = new User();
        user.setEmail(dto.getEmail().trim());
        user.setPassword(BcryptUtil.bcryptHash(dto.getPassword()));
        user.setFullName(dto.getFullName() != null ? dto.getFullName().trim() : null);
        user.setPhone(dto.getPhone() != null ? dto.getPhone().trim() : null);
        user.setRole(role.getName());
        user.setRoleEntity(role);
        user.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        user.setCreatedAt(LocalDate.now());
        user.setUpdatedAt(LocalDate.now());

        userRepository.persist(user);
        return user;
    }

    @Transactional
    public User update(AccountDto dto) {
        User user = userRepository.findById(dto.getUserId());
        if (user == null)
            throw new IllegalArgumentException("Không tìm thấy tài khoản");

        Role role = roleRepository.findById(dto.getRoleId());
        if (role == null)
            throw new IllegalArgumentException("Không tìm thấy vai trò");

        user.setEmail(dto.getEmail().trim());
        user.setFullName(dto.getFullName() != null ? dto.getFullName().trim() : null);
        user.setPhone(dto.getPhone() != null ? dto.getPhone().trim() : null);
        user.setRole(role.getName());
        user.setRoleEntity(role);
        user.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : user.getIsActive());
        user.setUpdatedAt(LocalDate.now());

        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            user.setPassword(BcryptUtil.bcryptHash(dto.getPassword().trim()));
        }

        userRepository.persist(user);
        return user;
    }

    /** Khoá / Mở khoá tài khoản */
    @Transactional
    public void toggleActive(Integer userId) {
        User user = userRepository.findById(userId);
        if (user == null)
            throw new IllegalArgumentException("Không tìm thấy tài khoản");
        user.setIsActive(!Boolean.TRUE.equals(user.getIsActive()));
        user.setUpdatedAt(LocalDate.now());
        userRepository.persist(user);
    }

    /** Đổi role cho tài khoản */
    @Transactional
    public void changeRole(Integer userId, Integer roleId) {
        User user = userRepository.findById(userId);
        if (user == null)
            throw new IllegalArgumentException("Không tìm thấy tài khoản");
        Role role = roleRepository.findById(roleId);
        if (role == null)
            throw new IllegalArgumentException("Không tìm thấy vai trò");
        user.setRole(role.getName());
        user.setRoleEntity(role);
        user.setUpdatedAt(LocalDate.now());
        userRepository.persist(user);
    }

    /** Xoá tài khoản */
    @Transactional
    public void delete(Integer userId) {
        userRepository.deleteById(userId);
    }

    /** Thống kê tài khoản */
    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", userRepository.count());
        stats.put("active", userRepository.countActive());
        stats.put("inactive", userRepository.count() - userRepository.countActive());
        return stats;
    }
}