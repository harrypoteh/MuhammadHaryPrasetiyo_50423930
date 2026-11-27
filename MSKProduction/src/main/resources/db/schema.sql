-- ============================================================
--  MSK Production - Skema Database MySQL
--  Aplikasi Pengelolaan Produksi Roti
--
--  Versi sederhana: hanya tiga tabel.
--    1. users    - akun admin untuk login
--    2. produk   - produk roti yang dihasilkan beserta stoknya
--    3. produksi - catatan kegiatan produksi (rencana dan hasil)
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    harga_jual DECIMAL(14,2) NOT NULL DEFAULT 0,
    stok DECIMAL(12,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Satu baris produksi menunjuk langsung ke produk yang dibuat, sehingga tidak
-- lagi memerlukan tabel pesanan, resep, bahan baku, maupun pemakaian bahan.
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

-- Akun admin bawaan: username admin / password admin123
INSERT IGNORE INTO users (username, password, nama, role)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', 'ADMIN');
