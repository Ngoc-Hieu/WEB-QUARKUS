-- =======================================================
-- PHARMACY MANAGEMENT DATABASE
-- Phiên bản sạch – sửa kiểu dữ liệu, index, FK
-- =======================================================

DROP DATABASE IF EXISTS pharmacy_management;
CREATE DATABASE pharmacy_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE pharmacy_management;

-- =======================================================
-- PHẦN 1: DDL – TẠO BẢNG
-- =======================================================

-- 1. USERS
CREATE TABLE USERS (
    user_id    INT          PRIMARY KEY AUTO_INCREMENT,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(50)  NOT NULL,          -- 'admin' | 'Pharmacist' | 'Storekeeper'
    is_active  TINYINT(1)   NOT NULL DEFAULT 1,
    phone      VARCHAR(20),
    created_at DATE         NOT NULL DEFAULT (CURDATE()),
    updated_at DATE         NOT NULL DEFAULT (CURDATE())
);

-- 2. DRUG_CATEGORIES
CREATE TABLE DRUG_CATEGORIES (
    category_id   INT          PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(255) NOT NULL,
    description   VARCHAR(500),
    active        TINYINT(1)   NOT NULL DEFAULT 1
);

-- 3. SUPPLIERS
CREATE TABLE SUPPLIERS (
    supplier_id    INT          PRIMARY KEY AUTO_INCREMENT,
    supplier_name  VARCHAR(255) NOT NULL,
    address        VARCHAR(500),
    phone          VARCHAR(20),
    email          VARCHAR(255),
    contact_person VARCHAR(255),
    status         VARCHAR(20)  NOT NULL DEFAULT 'Active',  -- 'Active' | 'Inactive'
    created_at     DATE         NOT NULL DEFAULT (CURDATE()),
    updated_at     DATE         NOT NULL DEFAULT (CURDATE())
);

-- 4. CUSTOMERS
CREATE TABLE CUSTOMERS (
    customer_id      INT          PRIMARY KEY AUTO_INCREMENT,
    full_name        VARCHAR(255) NOT NULL,
    phone            VARCHAR(20),
    email            VARCHAR(255),
    address          VARCHAR(500),
    membership_level INT          NOT NULL DEFAULT 1,
    points           DECIMAL(10,2) NOT NULL DEFAULT 0,
    created_at       DATE         NOT NULL DEFAULT (CURDATE()),
    updated_at       DATE         NOT NULL DEFAULT (CURDATE())
);

-- 5. SYSTEM_CONFIGURATIONS
CREATE TABLE SYSTEM_CONFIGURATIONS (
    config_id    INT          PRIMARY KEY AUTO_INCREMENT,
    config_key   VARCHAR(100) NOT NULL UNIQUE,
    config_value VARCHAR(500) NOT NULL,
    description  VARCHAR(500),
    updated_at   DATE         NOT NULL DEFAULT (CURDATE())
);

-- 6. EMPLOYEES
CREATE TABLE EMPLOYEES (
    employee_id INT          PRIMARY KEY AUTO_INCREMENT,
    user_id     INT          NOT NULL UNIQUE,
    full_name   VARCHAR(255) NOT NULL,
    gender      VARCHAR(10),
    dob         DATE,
    address     VARCHAR(500),
    phone       VARCHAR(20),
    position    VARCHAR(100),
    hire_date   DATE,
    status      VARCHAR(20)  NOT NULL DEFAULT 'Active',     -- 'Active' | 'Inactive'
    CONSTRAINT fk_emp_user FOREIGN KEY (user_id) REFERENCES USERS(user_id)
);

-- 7. MEDICINES
CREATE TABLE MEDICINES (
    medicine_id INT            PRIMARY KEY AUTO_INCREMENT,
    category_id INT            NOT NULL,
    code        VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(255)   NOT NULL,
    form        VARCHAR(100),
    producer    VARCHAR(255),
    sell_price  DECIMAL(15, 2) NOT NULL DEFAULT 0,
    expiry_date DATE,
    status      TINYINT(1)     NOT NULL DEFAULT 1,
    image       VARCHAR(500),
    created_at  DATE           NOT NULL DEFAULT (CURDATE()),
    CONSTRAINT fk_med_cat FOREIGN KEY (category_id) REFERENCES DRUG_CATEGORIES(category_id)
);

-- 8. INVENTORY
CREATE TABLE INVENTORY (
    inventory_id  INT         PRIMARY KEY AUTO_INCREMENT,
    medicine_id   INT         NOT NULL UNIQUE,
    quantity      INT         NOT NULL DEFAULT 0,
    min_threshold INT         NOT NULL DEFAULT 0,
    max_threshold INT,
    last_updated  DATE,
    remark        VARCHAR(500),
    CONSTRAINT fk_inv_med FOREIGN KEY (medicine_id) REFERENCES MEDICINES(medicine_id)
);

-- 9. BATCHES
CREATE TABLE BATCHES (
    batch_id     INT            PRIMARY KEY AUTO_INCREMENT,
    medicine_id  INT            NOT NULL,
    batch_code   VARCHAR(100)   NOT NULL,
    mfg_date     DATE,
    exp_date     DATE,
    qty_in       INT            NOT NULL DEFAULT 0,
    unit_cost    DECIMAL(15, 2) NOT NULL DEFAULT 0,
    stock_status VARCHAR(20)    NOT NULL DEFAULT 'Available', -- 'Available' | 'Expired' | 'Depleted'
    created_at   DATE           NOT NULL DEFAULT (CURDATE()),
    updated_at   DATE           NOT NULL DEFAULT (CURDATE()),
    CONSTRAINT fk_bat_med FOREIGN KEY (medicine_id) REFERENCES MEDICINES(medicine_id)
);

-- 10. ALERTS
CREATE TABLE ALERTS (
    alert_id   INT          PRIMARY KEY AUTO_INCREMENT,
    user_id    INT          NOT NULL,
    medicine_id INT         NOT NULL,
    alert_type VARCHAR(50)  NOT NULL,   -- 'Low Stock' | 'Expiring Soon' | 'Expired'
    message    VARCHAR(500) NOT NULL,
    is_read    TINYINT(1)   NOT NULL DEFAULT 0,
    created_at DATE         NOT NULL DEFAULT (CURDATE()),
    CONSTRAINT fk_alr_user FOREIGN KEY (user_id)     REFERENCES USERS(user_id),
    CONSTRAINT fk_alr_med  FOREIGN KEY (medicine_id) REFERENCES MEDICINES(medicine_id)
);

-- 11. IMPORT_RECEIPTS
CREATE TABLE IMPORT_RECEIPTS (
    import_id      INT            PRIMARY KEY AUTO_INCREMENT,
    supplier_id    INT            NOT NULL,
    employee_id    INT            NOT NULL,
    import_date    DATE           NOT NULL,
    total_amount   DECIMAL(15, 2) NOT NULL DEFAULT 0,
    payment_status VARCHAR(50)    NOT NULL DEFAULT 'Unpaid',  -- 'Unpaid' | 'Paid'
    note           VARCHAR(500),
    created_at     DATE           NOT NULL DEFAULT (CURDATE()),
    updated_at     DATE           NOT NULL DEFAULT (CURDATE()),
    CONSTRAINT fk_ir_sup FOREIGN KEY (supplier_id) REFERENCES SUPPLIERS(supplier_id),
    CONSTRAINT fk_ir_emp FOREIGN KEY (employee_id) REFERENCES EMPLOYEES(employee_id)
);

-- 12. IMPORT_ITEMS
CREATE TABLE IMPORT_ITEMS (
    import_item_id INT            PRIMARY KEY AUTO_INCREMENT,
    import_id      INT            NOT NULL,
    medicine_id    INT            NOT NULL,
    batch_id       INT,
    quantity       INT            NOT NULL DEFAULT 0,
    unit_cost      DECIMAL(15, 2) NOT NULL DEFAULT 0,
    exp_date       DATE,
    line_amount    DECIMAL(15, 2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_ii_import  FOREIGN KEY (import_id)   REFERENCES IMPORT_RECEIPTS(import_id),
    CONSTRAINT fk_ii_med     FOREIGN KEY (medicine_id) REFERENCES MEDICINES(medicine_id),
    CONSTRAINT fk_ii_batch   FOREIGN KEY (batch_id)    REFERENCES BATCHES(batch_id)
);

-- 13. SALES
CREATE TABLE SALES (
    sale_id        INT            PRIMARY KEY AUTO_INCREMENT,
    employee_id    INT            NOT NULL,
    customer_name  VARCHAR(255),
    sale_date      DATE           NOT NULL DEFAULT (CURDATE()),
    total_amount   DECIMAL(15, 2) NOT NULL DEFAULT 0,
    discount       DECIMAL(15, 2) NOT NULL DEFAULT 0,
    payment_method VARCHAR(50)    NOT NULL DEFAULT 'Tiền mặt',
    status         TINYINT(1)     NOT NULL DEFAULT 1,
    CONSTRAINT fk_sale_emp FOREIGN KEY (employee_id) REFERENCES EMPLOYEES(employee_id)
);

-- 14. SALES_DETAILS
CREATE TABLE SALES_DETAILS (
    detail_id   INT            PRIMARY KEY AUTO_INCREMENT,
    sale_id     INT            NOT NULL,
    medicine_id INT            NOT NULL,
    quantity    INT            NOT NULL DEFAULT 1,
    unit_price  DECIMAL(15, 2) NOT NULL DEFAULT 0,
    subtotal    DECIMAL(15, 2) NOT NULL DEFAULT 0,
    discount    DECIMAL(15, 2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_sd_sale FOREIGN KEY (sale_id)     REFERENCES SALES(sale_id),
    CONSTRAINT fk_sd_med  FOREIGN KEY (medicine_id) REFERENCES MEDICINES(medicine_id)
);

-- 15. INVOICES
CREATE TABLE INVOICES (
    invoice_id     INT            PRIMARY KEY AUTO_INCREMENT,
    employee_id    INT            NOT NULL,
    customer_id    INT,
    invoice_no     VARCHAR(50)    NOT NULL UNIQUE,
    invoice_date   DATE           NOT NULL DEFAULT (CURDATE()),
    payment_method VARCHAR(50)    NOT NULL DEFAULT 'Tiền mặt',
    payment_status VARCHAR(50)    NOT NULL DEFAULT 'Unpaid',
    sub_total      DECIMAL(15, 2) NOT NULL DEFAULT 0,
    discount_total DECIMAL(15, 2) NOT NULL DEFAULT 0,
    tax_total      DECIMAL(15, 2) NOT NULL DEFAULT 0,
    created_at     DATE           NOT NULL DEFAULT (CURDATE()),
    updated_at     DATE           NOT NULL DEFAULT (CURDATE()),
    CONSTRAINT fk_inv_emp  FOREIGN KEY (employee_id) REFERENCES EMPLOYEES(employee_id),
    CONSTRAINT fk_inv_cust FOREIGN KEY (customer_id) REFERENCES CUSTOMERS(customer_id)
);

-- 16. INVOICE_ITEMS
CREATE TABLE INVOICE_ITEMS (
    invoice_item_id INT            PRIMARY KEY AUTO_INCREMENT,
    invoice_id      INT            NOT NULL,
    medicine_id     INT            NOT NULL,
    batch_id        INT,
    quantity        INT            NOT NULL DEFAULT 1,
    unit_price      DECIMAL(15, 2) NOT NULL DEFAULT 0,
    discount        DECIMAL(15, 2) NOT NULL DEFAULT 0,
    vat             DECIMAL(15, 2) NOT NULL DEFAULT 0,
    line_total      DECIMAL(15, 2) NOT NULL DEFAULT 0,
    expiry_used     DATE,
    CONSTRAINT fk_invitem_inv FOREIGN KEY (invoice_id)  REFERENCES INVOICES(invoice_id),
    CONSTRAINT fk_invitem_med FOREIGN KEY (medicine_id) REFERENCES MEDICINES(medicine_id),
    CONSTRAINT fk_invitem_bat FOREIGN KEY (batch_id)    REFERENCES BATCHES(batch_id)
);

-- 17. REPORTS
CREATE TABLE REPORTS (
    report_id   INT          PRIMARY KEY AUTO_INCREMENT,
    user_id     INT          NOT NULL,
    report_type VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    file_path   VARCHAR(500),
    created_by  VARCHAR(255),
    created_at  DATE         NOT NULL DEFAULT (CURDATE()),
    CONSTRAINT fk_rep_user FOREIGN KEY (user_id) REFERENCES USERS(user_id)
);

-- 18. STOCK_CHECK_LOGS
CREATE TABLE STOCK_CHECK_LOGS (
    log_id       INT      PRIMARY KEY AUTO_INCREMENT,
    inventory_id INT      NOT NULL,
    medicine_id  INT      NOT NULL,
    checked_by   VARCHAR(255),
    check_date   DATE     NOT NULL,
    system_qty   INT      NOT NULL,
    actual_qty   INT      NOT NULL,
    diff_qty     INT      GENERATED ALWAYS AS (actual_qty - system_qty) STORED,
    note         TEXT,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_scl_inv FOREIGN KEY (inventory_id) REFERENCES INVENTORY(inventory_id),
    CONSTRAINT fk_scl_med FOREIGN KEY (medicine_id)  REFERENCES MEDICINES(medicine_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =======================================================
-- INDEX
-- =======================================================

CREATE INDEX idx_medicines_category  ON MEDICINES        (category_id);
CREATE INDEX idx_medicines_code      ON MEDICINES        (code);
CREATE INDEX idx_inventory_medicine  ON INVENTORY        (medicine_id);
CREATE INDEX idx_batches_medicine    ON BATCHES          (medicine_id);
CREATE INDEX idx_alerts_user         ON ALERTS           (user_id);
CREATE INDEX idx_alerts_medicine     ON ALERTS           (medicine_id);
CREATE INDEX idx_ir_supplier         ON IMPORT_RECEIPTS  (supplier_id);
CREATE INDEX idx_ir_employee         ON IMPORT_RECEIPTS  (employee_id);
CREATE INDEX idx_ii_import           ON IMPORT_ITEMS     (import_id);
CREATE INDEX idx_ii_medicine         ON IMPORT_ITEMS     (medicine_id);
CREATE INDEX idx_sales_employee      ON SALES            (employee_id);
CREATE INDEX idx_sales_date          ON SALES            (sale_date);
CREATE INDEX idx_sd_sale             ON SALES_DETAILS    (sale_id);
CREATE INDEX idx_sd_medicine         ON SALES_DETAILS    (medicine_id);
CREATE INDEX idx_inv_employee        ON INVOICES         (employee_id);
CREATE INDEX idx_inv_customer        ON INVOICES         (customer_id);
CREATE INDEX idx_invitem_invoice     ON INVOICE_ITEMS    (invoice_id);
CREATE INDEX idx_invitem_medicine    ON INVOICE_ITEMS    (medicine_id);
CREATE INDEX idx_scl_check_date      ON STOCK_CHECK_LOGS (check_date);
CREATE INDEX idx_scl_medicine        ON STOCK_CHECK_LOGS (medicine_id);
CREATE INDEX idx_scl_inventory       ON STOCK_CHECK_LOGS (inventory_id);

-- =======================================================
-- VIEW: Báo cáo tồn kho tổng hợp
-- =======================================================

CREATE OR REPLACE VIEW vw_inventory_report AS
SELECT
    i.inventory_id,
    m.medicine_id,
    m.code            AS medicine_code,
    m.name            AS medicine_name,
    m.form            AS medicine_form,
    dc.category_name,
    m.producer,
    m.sell_price,
    m.expiry_date,
    i.quantity,
    i.min_threshold,
    i.max_threshold,
    i.last_updated,
    i.remark,
    CASE
        WHEN i.quantity < i.min_threshold                           THEN 'LOW'
        WHEN i.max_threshold IS NOT NULL
             AND i.quantity > i.max_threshold                       THEN 'EXCESS'
        ELSE 'OK'
    END AS stock_status,
    CASE
        WHEN m.expiry_date < CURDATE()                              THEN 'EXPIRED'
        WHEN m.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY)  THEN 'EXPIRING_SOON'
        ELSE 'OK'
    END AS expiry_status,
    DATEDIFF(m.expiry_date, CURDATE())  AS days_until_expiry,
    (i.quantity * m.sell_price)         AS total_value
FROM       INVENTORY      i
JOIN       MEDICINES      m  ON i.medicine_id  = m.medicine_id
JOIN       DRUG_CATEGORIES dc ON m.category_id = dc.category_id
ORDER BY   m.name;

-- =======================================================
-- PHẦN 2: DML – DỮ LIỆU MẪU
-- =======================================================

-- USERS (password: 123456)
INSERT INTO USERS (email, password, role, is_active, phone, created_at, updated_at) VALUES
('admin@nhathuoc.com',      '123456', 'admin',       1, '0901234567', '2024-01-01', '2024-01-01'),
('duocsi@nhathuoc.com',     '123456', 'Pharmacist',  1, '0912345678', '2024-01-01', '2024-01-01'),
('khohang@nhathuoc.com',    '123456', 'Storekeeper', 1, '0987654321', '2024-01-01', '2024-01-01');

-- DRUG_CATEGORIES
INSERT INTO DRUG_CATEGORIES (category_name, description, active) VALUES
('Thuốc giảm đau – Hạ sốt',  'Paracetamol, Ibuprofen và các thuốc giảm đau thông thường', 1),
('Kháng sinh',                'Thuốc điều trị nhiễm khuẩn theo đơn bác sĩ',               1),
('Thực phẩm chức năng',       'Vitamin, khoáng chất, bổ sung sức đề kháng',                1),
('Thuốc tiêu hóa',            'Thuốc dạ dày, men tiêu hóa, trị táo bón',                  1),
('Thuốc tim mạch',            'Thuốc huyết áp, tim mạch – cần kê đơn',                    1);

-- SUPPLIERS
INSERT INTO SUPPLIERS (supplier_name, address, phone, email, contact_person, status, created_at, updated_at) VALUES
('Công ty Dược Hậu Giang',    'Cần Thơ',       '0292123456', 'contact@dhg.vn',       'Nguyễn Văn An',    'Active', '2024-01-01', '2024-01-01'),
('Công ty Dược Traphaco',     'Hà Nội',        '0243123456', 'info@traphaco.com',     'Trần Thị Bình',    'Active', '2024-01-02', '2024-01-02'),
('Công ty Domesco',           'Đồng Tháp',     '0277123456', 'order@domesco.com.vn',  'Lê Hoàng Cường',   'Active', '2024-01-03', '2024-01-03'),
('Công ty Dược Phẩm OPC',     'TP. Hồ Chí Minh','0283123456','opcsale@opc.com.vn',   'Phạm Thu Dung',    'Active', '2024-01-04', '2024-01-04');

-- CUSTOMERS
INSERT INTO CUSTOMERS (full_name, phone, email, address, membership_level, points, created_at, updated_at) VALUES
('Lê Thị Khách',   '0987654321', 'khachle@gmail.com',   'Hà Nội',      1, 150.00, '2024-03-01', '2024-03-01'),
('Phạm Văn Mua',   '0977665544', 'muapham@gmail.com',   'Hải Phòng',   2, 320.00, '2024-04-15', '2024-04-15'),
('Nguyễn Thị Lan', '0966554433', 'lannguyen@gmail.com', 'Đà Nẵng',     1,  80.00, '2024-05-10', '2024-05-10');

-- SYSTEM_CONFIGURATIONS
INSERT INTO SYSTEM_CONFIGURATIONS (config_key, config_value, description, updated_at) VALUES
('store_name',    'Nhà thuốc An Khang',    'Tên cửa hàng',          '2024-01-01'),
('hotline',       '1800 1234',             'Hotline hỗ trợ khách',  '2024-01-01'),
('tax_rate',      '10',                    'Thuế VAT (%)',           '2024-01-01'),
('alert_days',    '30',                    'Cảnh báo HH trước N ngày','2024-01-01');

-- EMPLOYEES
INSERT INTO EMPLOYEES (user_id, full_name, gender, dob, address, phone, position, hire_date, status) VALUES
(1, 'Quản Trị Viên',  'Nam', '1985-01-15', 'Hà Nội',          '0901234567', 'Quản trị hệ thống', '2024-01-01', 'Active'),
(2, 'Hoàng Văn Dược', 'Nam', '1995-08-20', 'Hà Nội',          '0912345678', 'Dược sĩ bán hàng',  '2024-01-01', 'Active'),
(3, 'Trần Thị Kho',   'Nữ', '1998-03-12', 'TP. Hồ Chí Minh', '0987654321', 'Nhân viên kho',     '2024-01-01', 'Active');

-- MEDICINES (10 thuốc mẫu đa dạng)
INSERT INTO MEDICINES (category_id, code, name, form, producer, sell_price, expiry_date, status, created_at) VALUES
(1, 'MED001', 'Panadol Extra 500mg',       'Viên nén',       'GSK',           15000.00, '2026-12-31', 1, '2024-01-10'),
(1, 'MED002', 'Ibuprofen 400mg',           'Viên bao phim',  'Domesco',       12000.00, '2026-08-31', 1, '2024-01-10'),
(2, 'MED003', 'Amoxicillin 500mg',         'Viên nang',      'Domesco',       20000.00, '2025-06-30', 1, '2024-01-10'),
(2, 'MED004', 'Azithromycin 250mg',        'Viên nén',       'Traphaco',      35000.00, '2026-03-31', 1, '2024-01-10'),
(3, 'MED005', 'Vitamin C 1000mg Effervescent','Viên sủi',    'Bayer',         45000.00, '2024-05-15', 1, '2024-01-10'), -- sắp hết hạn
(3, 'MED006', 'Vitamin D3 2000IU',         'Viên nang mềm',  'DHG Pharma',   55000.00, '2026-11-30', 1, '2024-02-01'),
(4, 'MED007', 'Omeprazole 20mg',           'Viên nang',      'OPC',           18000.00, '2026-07-31', 1, '2024-02-01'),
(4, 'MED008', 'Smecta 3g',                 'Bột pha uống',   'Ipsen',         25000.00, '2024-03-20', 1, '2024-02-01'), -- đã hết hạn
(5, 'MED009', 'Amlodipine 5mg',            'Viên nén',       'DHG Pharma',   22000.00, '2027-01-31', 1, '2024-03-01'),
(5, 'MED010', 'Losartan 50mg',             'Viên nén bao phim','Traphaco',    28000.00, '2027-06-30', 1, '2024-03-01');

-- INVENTORY (tổng kho – mỗi thuốc 1 dòng)
INSERT INTO INVENTORY (medicine_id, quantity, min_threshold, max_threshold, last_updated, remark) VALUES
(1,  1200,  200, 5000, '2024-05-01', 'Tồn kho bình thường'),
(2,   350,  100, 2000, '2024-05-01', 'Tồn kho bình thường'),
(3,    45,  100, 1500, '2024-05-01', 'Cần nhập thêm – dưới ngưỡng tối thiểu'),
(4,   600,  100, 2000, '2024-05-01', 'Tồn kho bình thường'),
(5,    80,   50,  500, '2024-05-01', 'Sắp hết hạn – cần xử lý'),
(6,  2800,  100, 2000, '2024-05-01', 'Vượt ngưỡng tối đa – tạm dừng nhập'),
(7,   420,  100, 2000, '2024-05-01', 'Tồn kho bình thường'),
(8,    15,   50,  500, '2024-05-01', 'Đã hết hạn – chờ hủy'),
(9,   900,  150, 3000, '2024-05-01', 'Tồn kho bình thường'),
(10,  500,  150, 3000, '2024-05-01', 'Tồn kho bình thường');

-- BATCHES
INSERT INTO BATCHES (medicine_id, batch_code, mfg_date, exp_date, qty_in, unit_cost, stock_status, created_at, updated_at) VALUES
(1, 'B-PAN-2401', '2024-01-01', '2026-12-31', 2000, 11000.00, 'Available', '2024-01-15', '2024-01-15'),
(2, 'B-IBU-2401', '2024-01-15', '2026-08-31', 1000, 9000.00,  'Available', '2024-01-20', '2024-01-20'),
(3, 'B-AMX-2401', '2024-02-01', '2025-06-30',  500, 15000.00, 'Available', '2024-02-10', '2024-02-10'),
(4, 'B-AZI-2401', '2024-02-15', '2026-03-31',  800, 27000.00, 'Available', '2024-02-20', '2024-02-20'),
(5, 'B-VTC-2312', '2023-12-01', '2024-05-15',  200,  35000.00,'Available', '2024-01-05', '2024-01-05'),
(6, 'B-VTD-2402', '2024-02-01', '2026-11-30', 3000, 42000.00, 'Available', '2024-02-15', '2024-02-15'),
(7, 'B-OME-2402', '2024-02-20', '2026-07-31',  600, 13000.00, 'Available', '2024-02-25', '2024-02-25'),
(8, 'B-SME-2312', '2023-09-01', '2024-03-20',  200, 19000.00, 'Expired',   '2023-09-10', '2024-04-01'),
(9, 'B-AML-2403', '2024-03-01', '2027-01-31', 1000, 17000.00, 'Available', '2024-03-10', '2024-03-10'),
(10,'B-LOS-2403', '2024-03-15', '2027-06-30',  700, 21000.00, 'Available', '2024-03-20', '2024-03-20');

-- ALERTS
INSERT INTO ALERTS (user_id, medicine_id, alert_type, message, is_read, created_at) VALUES
(3, 3, 'Low Stock',     'Amoxicillin 500mg xuống dưới ngưỡng tối thiểu (còn 45, min=100)', 0, '2024-05-01'),
(3, 5, 'Expiring Soon', 'Vitamin C 1000mg sắp hết hạn: 2024-05-15 (còn ít ngày)',          0, '2024-05-01'),
(3, 8, 'Expired',       'Smecta 3g đã hết hạn từ 2024-03-20 – cần xử lý hủy',             0, '2024-04-01'),
(3, 6, 'Excess Stock',  'Vitamin D3 tồn kho 2800 vượt ngưỡng tối đa (max=2000)',            0, '2024-05-01');

-- IMPORT_RECEIPTS
INSERT INTO IMPORT_RECEIPTS (supplier_id, employee_id, import_date, total_amount, payment_status, note, created_at, updated_at) VALUES
(1, 3, '2024-01-15', 22000000.00, 'Paid',   'Nhập hàng đợt 1 – Q1 2024',  '2024-01-15', '2024-01-15'),
(2, 3, '2024-02-20', 35000000.00, 'Paid',   'Nhập hàng đợt 2 – Q1 2024',  '2024-02-20', '2024-02-20'),
(3, 3, '2024-03-10', 18000000.00, 'Unpaid', 'Nhập hàng đợt 3 – Q1 2024',  '2024-03-10', '2024-03-10');

-- IMPORT_ITEMS
INSERT INTO IMPORT_ITEMS (import_id, medicine_id, batch_id, quantity, unit_cost, exp_date, line_amount) VALUES
(1, 1, 1, 2000, 11000.00, '2026-12-31', 22000000.00),
(2, 3, 3,  500, 15000.00, '2025-06-30',  7500000.00),
(2, 4, 4,  800, 27000.00, '2026-03-31', 21600000.00),
(3, 9, 9, 1000, 17000.00, '2027-01-31', 17000000.00),
(3,10,10,  700, 21000.00, '2027-06-30', 14700000.00);

-- SALES
INSERT INTO SALES (employee_id, customer_name, sale_date, total_amount, discount, payment_method, status) VALUES
(2, 'Lê Thị Khách',   '2024-04-10', 75000.00,  0.00, 'Tiền mặt',  1),
(2, 'Phạm Văn Mua',   '2024-04-15', 40000.00,  5000.00, 'Chuyển khoản', 1),
(2, 'Nguyễn Thị Lan', '2024-04-20', 90000.00,  0.00, 'Tiền mặt',  1);

-- SALES_DETAILS
INSERT INTO SALES_DETAILS (sale_id, medicine_id, quantity, unit_price, subtotal, discount) VALUES
(1, 1, 2, 15000.00, 30000.00, 0.00),
(1, 7, 2, 18000.00, 36000.00, 0.00),
(2, 2, 2, 12000.00, 24000.00, 0.00),
(2, 7, 1, 18000.00, 18000.00, 0.00),
(3, 4, 1, 35000.00, 35000.00, 0.00),
(3, 6, 1, 55000.00, 55000.00, 0.00);

-- INVOICES
INSERT INTO INVOICES (employee_id, customer_id, invoice_no, invoice_date, payment_method, payment_status, sub_total, discount_total, tax_total, created_at, updated_at) VALUES
(2, 1, 'INV-2024-001', '2024-04-10', 'Tiền mặt',      'Paid', 66000.00, 0.00,    6600.00, '2024-04-10', '2024-04-10'),
(2, 2, 'INV-2024-002', '2024-04-15', 'Chuyển khoản',  'Paid', 42000.00, 5000.00, 3700.00, '2024-04-15', '2024-04-15'),
(2, 3, 'INV-2024-003', '2024-04-20', 'Tiền mặt',      'Paid', 90000.00, 0.00,    9000.00, '2024-04-20', '2024-04-20');

-- INVOICE_ITEMS
INSERT INTO INVOICE_ITEMS (invoice_id, medicine_id, batch_id, quantity, unit_price, discount, vat, line_total, expiry_used) VALUES
(1, 1, 1, 2, 15000.00, 0.00, 10.00, 33000.00, '2026-12-31'),
(1, 7, 7, 2, 18000.00, 0.00, 10.00, 39600.00, '2026-07-31'),
(2, 2, 2, 2, 12000.00, 0.00, 10.00, 26400.00, '2026-08-31'),
(2, 7, 7, 1, 18000.00, 0.00, 10.00, 19800.00, '2026-07-31'),
(3, 4, 4, 1, 35000.00, 0.00, 10.00, 38500.00, '2026-03-31'),
(3, 6, 6, 1, 55000.00, 0.00, 10.00, 60500.00, '2026-11-30');

-- REPORTS
INSERT INTO REPORTS (user_id, report_type, description, file_path, created_by, created_at) VALUES
(1, 'Báo cáo tồn kho', 'Tồn kho tháng 4/2024', '/reports/inventory_apr2024.pdf', 'Admin', '2024-04-30'),
(1, 'Báo cáo doanh thu', 'Doanh thu tháng 4/2024', '/reports/revenue_apr2024.pdf', 'Admin', '2024-04-30');

-- STOCK_CHECK_LOGS (kiểm kê mẫu)
INSERT INTO STOCK_CHECK_LOGS (inventory_id, medicine_id, checked_by, check_date, system_qty, actual_qty, note, created_at) VALUES
(1,  1, 'khohang@nhathuoc.com', '2024-04-30', 1200, 1195, 'Lệch 5 viên do vỡ bao bì',   '2024-04-30 09:00:00'),
(2,  2, 'khohang@nhathuoc.com', '2024-04-30',  350,  350, 'Khớp số lượng',               '2024-04-30 09:10:00'),
(3,  3, 'khohang@nhathuoc.com', '2024-04-30',   45,   45, 'Khớp – cần nhập thêm gấp',   '2024-04-30 09:15:00'),
(9,  9, 'khohang@nhathuoc.com', '2024-04-30',  900,  912, 'Lệch +12 do nhập sót phiếu', '2024-04-30 09:30:00');