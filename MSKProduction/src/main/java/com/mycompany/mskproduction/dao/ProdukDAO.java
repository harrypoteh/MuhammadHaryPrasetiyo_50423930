package com.mycompany.mskproduction.dao;

import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.model.Produk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public List<Produk> findAll(String keyword) throws SQLException {
        String sql = "SELECT * FROM produk WHERE nama LIKE ? OR kode LIKE ? ORDER BY nama";
        List<Produk> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            String search = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            statement.setString(1, search);
            statement.setString(2, search);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(map(result));
                }
            }
        }
        return items;
    }

    public List<Produk> findAll() throws SQLException {
        return findAll("");
    }

    public Produk findById(int id) throws SQLException {
        String sql = "SELECT * FROM produk WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public void insert(Produk item) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, harga_jual, stok) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, item);
            statement.executeUpdate();
        }
    }

    public void update(Produk item) throws SQLException {
        String sql = "UPDATE produk SET kode = ?, nama = ?, harga_jual = ?, stok = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, item);
            statement.setInt(5, item.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM produk WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM produk");
                ResultSet result = statement.executeQuery()) {
            return result.next() ? result.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement statement, Produk item) throws SQLException {
        statement.setString(1, item.getKode());
        statement.setString(2, item.getNama());
        statement.setBigDecimal(3, item.getHargaJual());
        statement.setBigDecimal(4, item.getStok());
    }

    private Produk map(ResultSet result) throws SQLException {
        return new Produk(result.getInt("id"), result.getString("kode"), result.getString("nama"),
                result.getBigDecimal("harga_jual"), result.getBigDecimal("stok"));
    }
}
