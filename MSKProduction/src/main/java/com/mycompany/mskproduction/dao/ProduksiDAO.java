package com.mycompany.mskproduction.dao;

import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.model.Produksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel {@code produksi}.
 *
 * <p>Setiap baris produksi menunjuk langsung ke satu produk, sehingga query di
 * sini hanya menggabungkan tabel {@code produksi} dengan tabel {@code produk}
 * untuk memperoleh kode dan nama produk.</p>
 */
public class ProduksiDAO {

    private static final String SELECT_BASE = "SELECT pr.*, pd.kode AS kode_produk, pd.nama AS nama_produk "
            + "FROM produksi pr "
            + "JOIN produk pd ON pd.id = pr.produk_id ";

    /** Produksi yang masih berjalan, diurutkan dari yang paling lama. */
    public List<Produksi> findBerjalan() throws SQLException {
        String sql = SELECT_BASE + "WHERE pr.status = 'BERJALAN' ORDER BY pr.tanggal_mulai";
        return query(sql, null, null);
    }

    /** Produksi selesai pada rentang tanggal selesai. */
    public List<Produksi> findRiwayat(LocalDate from, LocalDate to) throws SQLException {
        String sql = SELECT_BASE + "WHERE pr.status = 'SELESAI' "
                + "AND DATE(pr.tanggal_selesai) BETWEEN ? AND ? ORDER BY pr.tanggal_selesai DESC";
        return query(sql, from, to);
    }

    /** Seluruh produksi pada rentang tanggal mulai, dipakai dashboard. */
    public List<Produksi> findAll(LocalDate from, LocalDate to) throws SQLException {
        String sql = SELECT_BASE + "WHERE DATE(pr.tanggal_mulai) BETWEEN ? AND ? "
                + "ORDER BY pr.tanggal_mulai DESC, pr.id DESC";
        return query(sql, from, to);
    }

    public Produksi findById(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE pr.id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public int countBerjalan() throws SQLException {
        return count("SELECT COUNT(*) FROM produksi WHERE status = 'BERJALAN'");
    }

    public int countSelesai(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produksi WHERE status = 'SELESAI' "
                + "AND DATE(tanggal_selesai) BETWEEN ? AND ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    /** Jumlah unit hasil produksi selesai pada rentang tanggal. */
    public int sumHasil(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COALESCE(SUM(jumlah_hasil), 0) FROM produksi WHERE status = 'SELESAI' "
                + "AND DATE(tanggal_selesai) BETWEEN ? AND ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    /**
     * Membuat kode produksi berikutnya dengan pola {@code PRD-001}.
     *
     * <p>Nomor diambil dari kode terbesar yang sudah ada, sehingga kode tetap
     * berurutan meskipun ada baris yang dihapus.</p>
     */
    public String nextKode() throws SQLException {
        String sql = "SELECT kode FROM produksi WHERE kode LIKE 'PRD-%' "
                + "ORDER BY CAST(SUBSTRING(kode, 5) AS UNSIGNED) DESC LIMIT 1";
        int nomor = 1;
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                try {
                    nomor = Integer.parseInt(result.getString("kode").substring(4)) + 1;
                } catch (NumberFormatException ex) {
                    nomor = 1;
                }
            }
        }
        return String.format("PRD-%03d", nomor);
    }

    /** Menyimpan produksi baru berstatus BERJALAN. */
    public void insert(Produksi item) throws SQLException {
        String sql = "INSERT INTO produksi (kode, produk_id, jumlah_rencana, tanggal_mulai, status, catatan) "
                + "VALUES (?, ?, ?, NOW(), 'BERJALAN', ?)";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getKode());
            statement.setInt(2, item.getProdukId());
            statement.setInt(3, item.getJumlahRencana());
            statement.setString(4, item.getCatatan());
            statement.executeUpdate();
        }
    }

    /** Menandai produksi selesai beserta jumlah hasilnya. */
    public void tandaiSelesai(int id, int jumlahHasil) throws SQLException {
        String sql = "UPDATE produksi SET status = 'SELESAI', jumlah_hasil = ?, tanggal_selesai = NOW() "
                + "WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, jumlahHasil);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    /** Menghapus satu data produksi. */
    public void delete(int id) throws SQLException {
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM produksi WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private int count(String sql) throws SQLException {
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            return result.next() ? result.getInt(1) : 0;
        }
    }

    private List<Produksi> query(String sql, LocalDate from, LocalDate to) throws SQLException {
        List<Produksi> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (from != null && to != null) {
                statement.setDate(1, Date.valueOf(from));
                statement.setDate(2, Date.valueOf(to));
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(map(result));
                }
            }
        }
        return items;
    }

    private Produksi map(ResultSet result) throws SQLException {
        Produksi item = new Produksi();
        item.setId(result.getInt("id"));
        item.setKode(result.getString("kode"));
        item.setProdukId(result.getInt("produk_id"));
        item.setKodeProduk(result.getString("kode_produk"));
        item.setNamaProduk(result.getString("nama_produk"));
        item.setJumlahRencana(result.getInt("jumlah_rencana"));
        int hasil = result.getInt("jumlah_hasil");
        item.setJumlahHasil(result.wasNull() ? null : hasil);
        item.setTanggalMulai(result.getTimestamp("tanggal_mulai").toLocalDateTime());
        if (result.getTimestamp("tanggal_selesai") != null) {
            item.setTanggalSelesai(result.getTimestamp("tanggal_selesai").toLocalDateTime());
        }
        item.setStatus(result.getString("status"));
        item.setCatatan(result.getString("catatan"));
        return item;
    }
}
