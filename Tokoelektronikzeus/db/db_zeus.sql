-- ============================================================
--  DATABASE: db_toko_elektronik_zeus
--  Import file ini di phpMyAdmin: Import > pilih file ini
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_toko_elektronik_zeus
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_toko_elektronik_zeus;

-- ------------------------------------------------------------
--  Tabel: users
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    namalengkap VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data awal user admin
INSERT INTO users (username, password, namalengkap) VALUES
('admin', 'admin123', 'Administrator');

-- ------------------------------------------------------------
--  Tabel: barang
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS barang (
    kode_barang VARCHAR(20)    NOT NULL,
    nama_barang VARCHAR(100)   NOT NULL,
    kategori    VARCHAR(50)    NOT NULL,
    harga       DECIMAL(15, 2) NOT NULL DEFAULT 0,
    stok        INT            NOT NULL DEFAULT 0,
    PRIMARY KEY (kode_barang)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data awal barang
INSERT INTO barang (kode_barang, nama_barang, kategori, harga, stok) VALUES
('ELK001', 'Mouse Wireless',      'Aksesoris', 150000.00, 20),
('ELK002', 'Keyboard Mechanical', 'Aksesoris', 450000.00, 10);