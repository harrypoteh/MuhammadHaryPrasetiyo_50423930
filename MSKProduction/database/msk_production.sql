-- ============================================================
--  MSK Production - Skrip Database
--  Aplikasi Pengelolaan Produksi Roti
--
--  Cara pakai (phpMyAdmin atau MySQL CLI):
--      mysql -u root -p < database/msk_production.sql
--
--  Skrip ini membuat database msk_production beserta tiga tabel
--  yang dipakai aplikasi:
--      1. users    - akun admin untuk login
--      2. produk   - produk roti yang dihasilkan beserta stoknya
--      3. produksi - catatan kegiatan produksi (rencana dan hasil)
--
--  Catatan: aplikasi juga dapat menyiapkan database ini secara
--  otomatis saat pertama kali dijalankan, memakai berkas
--  src/main/resources/db/schema.sql dan seed.sql.
-- ============================================================

CREATE DATABASE IF NOT EXISTS `msk_production`
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `msk_production`;

-- ------------------------------------------------------------
-- 1. Tabel users: akun admin
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 2. Tabel produk: produk jadi dan stoknya
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    harga_jual DECIMAL(14,2) NOT NULL DEFAULT 0,
    stok DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- 3. Tabel produksi: kegiatan produksi
--    Satu baris menunjuk langsung ke produk yang dibuat,
--    sehingga tidak memerlukan tabel pesanan atau resep.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS produksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(30) NOT NULL UNIQUE,
    produk_id INT NOT NULL,
    jumlah_rencana INT NOT NULL,
    jumlah_hasil INT DEFAULT NULL,
    tanggal_mulai DATETIME NOT NULL,
    tanggal_selesai DATETIME DEFAULT NULL,
    status ENUM('BERJALAN','SELESAI') NOT NULL DEFAULT 'BERJALAN',
    catatan VARCHAR(255) DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_produksi_produk FOREIGN KEY (produk_id) REFERENCES produk(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Akun admin bawaan: username admin / password admin123
-- Password disimpan sebagai hash SHA-256.
-- ------------------------------------------------------------
INSERT IGNORE INTO users (username, password, nama, role)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', 'ADMIN');

-- ------------------------------------------------------------
-- Data contoh
-- ------------------------------------------------------------
INSERT IGNORE INTO produk (kode, nama, harga_jual, stok) VALUES
('PR-001', 'Roti Tawar Gandum', 22000.00, 25.00),
('PR-002', 'Roti Manis Keju', 8500.00, 40.00),
('PR-003', 'Roti Sobek Cokelat', 18000.00, 18.00);

INSERT IGNORE INTO produksi (kode, produk_id, jumlah_rencana, jumlah_hasil,
                             tanggal_mulai, tanggal_selesai, status, catatan)
SELECT 'PRD-001', id, 30, 30, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY,
       'SELESAI', 'Produksi contoh (riwayat)'
FROM produk WHERE kode = 'PR-003';

INSERT IGNORE INTO produksi (kode, produk_id, jumlah_rencana, jumlah_hasil,
                             tanggal_mulai, tanggal_selesai, status, catatan)
SELECT 'PRD-002', id, 50, 48, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY,
       'SELESAI', 'Hasil kurang 2 unit karena adonan gagal mengembang'
FROM produk WHERE kode = 'PR-002';

INSERT IGNORE INTO produksi (kode, produk_id, jumlah_rencana, jumlah_hasil,
                             tanggal_mulai, tanggal_selesai, status, catatan)
SELECT 'PRD-003', id, 40, NULL, NOW(), NULL,
       'BERJALAN', 'Produksi contoh yang masih berjalan'
FROM produk WHERE kode = 'PR-001';

-- ------------------------------------------------------------
-- Hasil akhir: 3 tabel, 1 akun admin, 3 produk, 3 produksi
-- ------------------------------------------------------------
SELECT 'users' AS tabel, COUNT(*) AS jumlah FROM users
UNION ALL SELECT 'produk', COUNT(*) FROM produk
UNION ALL SELECT 'produksi', COUNT(*) FROM produksi;
