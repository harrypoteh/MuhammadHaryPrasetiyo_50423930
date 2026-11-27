package com.mycompany.mskproduction.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Produk jadi yang dihasilkan dari proses produksi (tabel {@code produk}).
 *
 * <p>Selain dipakai sebagai model tampilan, kelas ini adalah entity Hibernate
 * sehingga dapat dibaca lewat {@code org.hibernate.Session}.</p>
 */
@Entity
@Table(name = "produk")
public class Produk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "kode", nullable = false, unique = true, length = 20)
    private String kode;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "harga_jual", nullable = false, precision = 14, scale = 2)
    private BigDecimal hargaJual = BigDecimal.ZERO;

    @Column(name = "stok", nullable = false, precision = 12, scale = 2)
    private BigDecimal stok = BigDecimal.ZERO;

    public Produk() {
    }

    public Produk(int id, String kode, String nama, BigDecimal hargaJual, BigDecimal stok) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
    }

    public BigDecimal getStok() {
        return stok;
    }

    public void setStok(BigDecimal stok) {
        this.stok = stok;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
