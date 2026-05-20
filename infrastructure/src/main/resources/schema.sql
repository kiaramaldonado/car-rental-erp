-- Car Rental ERP — Esquema de Base de Datos
-- Canarias, España — IGIC 7%
-- MySQL 8.x

CREATE DATABASE IF NOT EXISTS car_rental_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE car_rental_erp;

-- Usuarios del sistema (login + roles)
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)    NOT NULL UNIQUE,
    password_hash   VARCHAR(100)   NOT NULL,
    full_name       VARCHAR(100)   NOT NULL,
    email           VARCHAR(100),
    role            VARCHAR(20)    NOT NULL,
    active          TINYINT(1)     NOT NULL DEFAULT 1,
    last_login_at   DATETIME,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- Vehículos
CREATE TABLE IF NOT EXISTS vehicles (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    make            VARCHAR(50)    NOT NULL,
    model           VARCHAR(50)    NOT NULL,
    year            INT            NOT NULL,
    license_plate   VARCHAR(20)    NOT NULL UNIQUE,
    color           VARCHAR(30),
    category        VARCHAR(20)    NOT NULL,
    fuel_type       VARCHAR(20)    NOT NULL,
    transmission    VARCHAR(20)    NOT NULL,
    seats           INT            NOT NULL DEFAULT 5,
    daily_rate      DECIMAL(10,2)  NOT NULL,
    status          VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    mileage         INT            NOT NULL DEFAULT 0,
    image_url       VARCHAR(500),
    current_location VARCHAR(100),                      -- where the vehicle physically is
    notes           TEXT,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_vehicles_status (status),
    INDEX idx_vehicles_category (category)
) ENGINE=InnoDB;

-- Clientes
CREATE TABLE IF NOT EXISTS customers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name      VARCHAR(50)    NOT NULL,
    last_name       VARCHAR(50)    NOT NULL,
    email           VARCHAR(100)   NOT NULL UNIQUE,
    phone           VARCHAR(20)    NOT NULL,
    address         VARCHAR(200),
    city            VARCHAR(50),
    country         VARCHAR(50),
    driver_license  VARCHAR(30)    NOT NULL UNIQUE,
    license_expiry  DATE,
    date_of_birth   DATE,
    loyalty_points  INT            NOT NULL DEFAULT 0,
    notes           TEXT,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customers_email (email),
    INDEX idx_customers_license (driver_license)
) ENGINE=InnoDB;

-- Reservas
CREATE TABLE IF NOT EXISTS reservations (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_number  VARCHAR(20)    NOT NULL UNIQUE,
    customer_id         BIGINT         NOT NULL,
    vehicle_id          BIGINT         NOT NULL,
    start_date          DATE           NOT NULL,
    end_date            DATE           NOT NULL,
    pickup_location     VARCHAR(200),
    return_location     VARCHAR(200),
    status              VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    daily_rate          DECIMAL(10,2)  NOT NULL,
    total_amount        DECIMAL(10,2)  NOT NULL,
    deposit_amount      DECIMAL(10,2),
    extra_charges       DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    discount_amount     DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    notes               TEXT,
    created_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    FOREIGN KEY (vehicle_id)  REFERENCES vehicles(id)  ON DELETE RESTRICT,
    INDEX idx_reservations_status (status),
    INDEX idx_reservations_customer (customer_id),
    INDEX idx_reservations_vehicle (vehicle_id),
    INDEX idx_reservations_dates (start_date, end_date)
) ENGINE=InnoDB;

-- Facturas
CREATE TABLE IF NOT EXISTS invoices (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number  VARCHAR(20)    NOT NULL UNIQUE,
    reservation_id  BIGINT         NOT NULL,
    issue_date      DATE           NOT NULL,
    due_date        DATE           NOT NULL,
    payment_date    DATE,
    status          VARCHAR(20)    NOT NULL DEFAULT 'DRAFT',
    payment_method  VARCHAR(20),
    subtotal        DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    tax_rate        DECIMAL(5,2)   NOT NULL DEFAULT 0.07,   -- IGIC general
    tax_amount      DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    total           DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    notes           TEXT,
    created_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE RESTRICT,
    INDEX idx_invoices_status (status),
    INDEX idx_invoices_due_date (due_date)
) ENGINE=InnoDB;

-- Líneas de Factura
CREATE TABLE IF NOT EXISTS invoice_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id  BIGINT         NOT NULL,
    description VARCHAR(200)   NOT NULL,
    quantity    DECIMAL(10,2)  NOT NULL,
    unit_price  DECIMAL(10,2)  NOT NULL,
    amount      DECIMAL(10,2)  NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE,
    INDEX idx_invoice_items_invoice (invoice_id)
) ENGINE=InnoDB;

-- Mantenimiento
CREATE TABLE IF NOT EXISTS maintenance_records (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id           BIGINT         NOT NULL,
    service_date         DATE           NOT NULL,
    maintenance_type     VARCHAR(30)    NOT NULL,
    description          VARCHAR(300)   NOT NULL,
    cost                 DECIMAL(10,2)  NOT NULL,
    mileage_at_service   INT            NOT NULL,
    next_service_mileage INT,
    next_service_date    DATE,
    technician_name      VARCHAR(100),
    workshop_name        VARCHAR(100),
    is_completed         TINYINT(1)     NOT NULL DEFAULT 1,
    notes                TEXT,
    created_at           DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    INDEX idx_maintenance_vehicle (vehicle_id),
    INDEX idx_maintenance_date (service_date)
) ENGINE=InnoDB;

-- ── Datos de muestra ─────────────────────────────────────────────────────────
INSERT IGNORE INTO vehicles (make, model, year, license_plate, color, category, fuel_type, transmission, seats, daily_rate, status, mileage, image_url)
VALUES
('Seat',    'Ibiza',     2023, '1234 GBC', 'Blanco',  'COMPACT',     'GASOLINE', 'MANUAL',    5, 35.00, 'AVAILABLE', 18200,
 'https://images.unsplash.com/photo-1471444928139-48c5bf5173f8?w=400'),
('Renault', 'Clio',      2023, '5678 HBT', 'Rojo',    'ECONOMY',     'GASOLINE', 'MANUAL',    5, 32.00, 'AVAILABLE', 21500,
 'https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=400'),
('Toyota',  'Corolla',   2022, '9012 JCV', 'Gris',    'COMPACT',     'HYBRID',   'AUTOMATIC', 5, 45.00, 'AVAILABLE', 15200,
 'https://images.unsplash.com/photo-1623869675781-80aa31012a5a?w=400'),
('Volkswagen','Golf',    2024, '3456 KFP', 'Azul',    'COMPACT',     'GASOLINE', 'AUTOMATIC', 5, 50.00, 'AVAILABLE',  8900,
 'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?w=400'),
('Hyundai', 'Tucson',    2023, '7890 LRD', 'Azul',    'SUV',         'DIESEL',   'AUTOMATIC', 5, 70.00, 'AVAILABLE', 12700,
 '/img/vehicles/tucson.jpg'),
('BMW',     'Serie 3',   2024, '2345 MGT', 'Negro',   'LUXURY',      'GASOLINE', 'AUTOMATIC', 5,140.00, 'AVAILABLE',  4100,
 'https://images.unsplash.com/photo-1555215695-3004980ad54e?w=400'),
('Tesla',   'Model 3',   2024, '6789 NSV', 'Blanco',  'ELECTRIC',    'ELECTRIC', 'AUTOMATIC', 5, 95.00, 'AVAILABLE',  3100,
 'https://images.unsplash.com/photo-1560958089-b8a1929cea89?w=400'),
('Ford',    'Mustang',   2022, '1357 PHX', 'Rojo',    'CONVERTIBLE', 'GASOLINE', 'AUTOMATIC', 4,120.00, 'AVAILABLE', 22100,
 'https://images.unsplash.com/photo-1584345604476-8ec5e12e42dd?w=400'),
('Citroen', 'Berlingo',  2022, '2468 RZP', 'Gris',    'VAN',         'DIESEL',   'MANUAL',    7, 65.00, 'AVAILABLE', 41000,
 '/img/vehicles/berlingo.jpg');

INSERT IGNORE INTO customers (first_name, last_name, email, phone, address, city, country, driver_license, license_expiry, date_of_birth, loyalty_points)
VALUES
('Pablo',   'García Rodríguez',  'pablo.garcia@correo.es',     '+34 928 12 34 56', 'Calle Mayor 12',          'Las Palmas de Gran Canaria', 'España', '12345678A', '2027-06-15', '1988-03-22', 150),
('María',   'Hernández Pérez',   'maria.hernandez@correo.es',  '+34 922 87 65 43', 'Avda. Tres de Mayo 45',   'Santa Cruz de Tenerife',     'España', '23456789B', '2026-11-30', '1975-07-14',  80),
('Carmen',  'González Suárez',   'carmen.gonzalez@correo.es',  '+34 928 55 44 33', 'Plaza de España 7',       'Telde',                      'España', '34567890C', '2028-03-20', '1992-12-01', 320),
('Juan',    'Martín Ramírez',    'juan.martin@correo.es',      '+34 922 66 77 88', 'Calle Castillo 23',       'La Laguna',                  'España', '45678901D', '2025-09-10', '1985-05-30',  45),
('Lucía',   'Cabrera Díaz',      'lucia.cabrera@correo.es',    '+34 928 11 22 33', 'Calle León y Castillo 8', 'Las Palmas de Gran Canaria', 'España', '56789012E', '2029-04-25', '1995-08-17', 210);
