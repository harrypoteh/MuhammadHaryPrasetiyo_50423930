package com.mycompany.mskproduction.service;

import com.mycompany.mskproduction.dao.ProduksiDAO;
import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.model.Produksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Logika bisnis proses produksi pada versi sederhana (tiga tabel).
 *
 * <p>Alur produksi hanya melibatkan tabel {@code produksi} dan
 * {@code produk}:</p>
 * <ol>
 *   <li>membuat data produksi berstatus <b>BERJALAN</b> untuk sebuah produk
 *       beserta jumlah rencananya;</li>
 *   <li>menyelesaikan produksi: menyimpan jumlah hasil dan menambah stok
 *       produk jadi sesuai hasil tersebut.</li>
 * </ol>
 *
 * <p>Kedua operasi yang mengubah stok dijalankan dalam satu transaksi agar data
 * produksi dan stok produk tidak pernah berbeda.</p>
 */
public class ProductionService {

    private final ProduksiDAO produksiDAO = new ProduksiDAO();

    /**
     * Mencatat produksi baru untuk sebuah produk.
     *
     * @param produkId      id produk yang akan dibuat
     * @param jumlahRencana jumlah unit yang direncanakan
     * @param catatan       catatan tambahan, boleh {@code null}
     * @return kode produksi yang baru dibuat, misalnya {@code PRD-004}
     */
    public String mulaiProduksi(int produkId, int jumlahRencana, String catatan) throws SQLException {
        if (jumlahRencana <= 0) {
            throw new IllegalArgumentException("Jumlah rencana produksi harus lebih dari nol.");
        }
        Produksi item = new Produksi();
        item.setKode(produksiDAO.nextKode());
        item.setProdukId(produkId);
        item.setJumlahRencana(jumlahRencana);
        item.setCatatan(catatan == null || catatan.isBlank() ? null : catatan.trim());
        produksiDAO.insert(item);
        return item.getKode();
    }

    /**
     * Menyelesaikan produksi: simpan hasil lalu tambahkan ke stok produk jadi.
     *
     * @param produksiId id data produksi yang akan diselesaikan
     * @param jumlahHasil jumlah unit yang benar-benar dihasilkan
     */
    public void selesaikanProduksi(int produksiId, int jumlahHasil) throws SQLException {
        if (jumlahHasil < 0) {
            throw new IllegalArgumentException("Jumlah hasil produksi tidak boleh negatif.");
        }
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int produkId;
                String status;
                String sql = "SELECT produk_id, status FROM produksi WHERE id = ? FOR UPDATE";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, produksiId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new IllegalStateException("Data produksi tidak ditemukan.");
                        }
                        produkId = result.getInt("produk_id");
                        status = result.getString("status");
                    }
                }
                if (!"BERJALAN".equals(status)) {
                    throw new IllegalStateException("Produksi ini sudah diselesaikan sebelumnya.");
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE produksi SET status = 'SELESAI', jumlah_hasil = ?, tanggal_selesai = NOW() "
                        + "WHERE id = ?")) {
                    statement.setInt(1, jumlahHasil);
                    statement.setInt(2, produksiId);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE produk SET stok = stok + ? WHERE id = ?")) {
                    statement.setInt(1, jumlahHasil);
                    statement.setInt(2, produkId);
                    statement.executeUpdate();
                }

                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
