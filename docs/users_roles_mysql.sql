DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;

CREATE TABLE roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATE,
    updated_at DATE
);

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50),
    role_id INT,
    full_name VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    phone VARCHAR(30),
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at DATE,
    updated_at DATE,
    CONSTRAINT fk_users_roles FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

INSERT INTO roles (name, display_name, description, is_active, created_at, updated_at)
VALUES
('ADMIN', 'Quản trị viên', 'Toàn quyền hệ thống', 1, CURDATE(), CURDATE()),
('PHARMACIST', 'Dược sĩ', 'Bán hàng', 1, CURDATE(), CURDATE()),
('STOREKEEPER', 'Nhân viên kho', 'Kiểm tra kho', 1, CURDATE(), CURDATE());
