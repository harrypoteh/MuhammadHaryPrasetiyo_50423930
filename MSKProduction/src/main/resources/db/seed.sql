-- ============================================================
--  Data contoh MSK Production
--
--  Skrip ini aman dijalankan berulang kali:
--    - produk contoh hanya ditambahkan bila tabel produk masih kosong;
--    - produksi contoh hanya ditambahkan bila tabel produksi masih kosong.
--  Tabel users sudah diisi akun admin pada schema.sql.
-- ============================================================

-- Penanda kondisi tabel, dipakai pada pernyataan INSERT di bawah.
SET @produk_kosong = (SELECT COUNT(*) = 0 FROM produk);
SET @produksi_kosong = (SELECT COUNT(*) = 0 FROM produksi);

INSERT INTO produk (kode, nama, harga_jual, stok)
SELECT v.kode, v.nama, v.harga_jual, v.stok
FROM (
    SELECT 'PR-001' AS kode, 'Roti Tawar Gandum' AS nama,
           22000.00 AS harga_jual, 25.00 AS stok
    UNION ALL SELECT 'PR-002', 'Roti Manis Keju', 8500.00, 40.00
    UNION ALL SELECT 'PR-003', 'Roti Sobek Cokelat', 18000.00, 18.00
) v
WHERE @produk_kosong;

-- Riwayat produksi yang sudah selesai
INSERT INTO produksi (kode, produk_id, jumlah_rencana, jumlah_hasil,
                      tanggal_mulai, tanggal_selesai, status, catatan)
SELECT 'PRD-001', id, 30, 30, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY,
       'SELESAI', 'Produksi contoh (riwayat)'
FROM produk WHERE kode = 'PR-003' AND @produksi_kosong;

INSERT INTO produksi (kode, produk_id, jumlah_rencana, jumlah_hasil,
                      tanggal_mulai, tanggal_selesai, status, catatan)
SELECT 'PRD-002', id, 50, 48, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY,
       'SELESAI', 'Hasil kurang 2 unit karena adonan gagal mengembang'
FROM produk WHERE kode = 'PR-002' AND @produksi_kosong;

-- Produksi yang masih berjalan, siap diselesaikan lewat menu Produksi
INSERT INTO produksi (kode, produk_id, jumlah_rencana, jumlah_hasil,
                      tanggal_mulai, tanggal_selesai, status, catatan)
SELECT 'PRD-003', id, 40, NULL, NOW(), NULL,
       'BERJALAN', 'Produksi contoh yang masih berjalan'
FROM produk WHERE kode = 'PR-001' AND @produksi_kosong;
