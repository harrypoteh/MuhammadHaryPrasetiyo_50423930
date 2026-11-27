package com.mycompany.mskproduction.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;

/**
 * Satu kegiatan produksi (tabel {@code produksi}).
 *
 * <p>Setiap baris menunjuk langsung ke produk yang dibuat, sehingga tidak lagi
 * memerlukan tabel pesanan maupun resep. Kelas ini juga merupakan entity
 * Hibernate agar dapat dibaca lewat {@code org.hibernate.Session}.</p>
 */
@Entity
@Table(name = "produksi")
public class Produksi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "kode", nullable = false, unique = true, length = 30)
    private String kode;

    @Column(name = "produk_id", nullable = false)
    private int produkId;

    @Column(name = "jumlah_rencana", nullable = false)
    private int jumlahRencana;

    @Column(name = "jumlah_hasil")
    private Integer jumlahHasil;

    @Column(name = "tanggal_mulai", nullable = false)
    private LocalDateTime tanggalMulai;

    @Column(name = "tanggal_selesai")
    private LocalDateTime tanggalSelesai;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "catatan", length = 255)
    private String catatan;

    /** Nama produk hasil join, hanya untuk tampilan (bukan kolom tabel). */
    @Transient
    private String namaProduk;

    /** Kode produk hasil join, hanya untuk tampilan (bukan kolom tabel). */
    @Transient
    private String kodeProduk;

    public Produksi() {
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

    public int getProdukId() {
        return produkId;
    }

    public void setProdukId(int produkId) {
        this.produkId = produkId;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public void setKodeProduk(String kodeProduk) {
        this.kodeProduk = kodeProduk;
    }

    public int getJumlahRencana() {
        return jumlahRencana;
    }

    public void setJumlahRencana(int jumlahRencana) {
        this.jumlahRencana = jumlahRencana;
    }

    public Integer getJumlahHasil() {
        return jumlahHasil;
    }

    public void setJumlahHasil(Integer jumlahHasil) {
        this.jumlahHasil = jumlahHasil;
    }

    public LocalDateTime getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(LocalDateTime tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public LocalDateTime getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDateTime tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public boolean isBerjalan() {
        return "BERJALAN".equals(status);
    }

    /** Selisih jumlah hasil terhadap rencana; 0 bila belum ada hasil. */
    public int getSelisih() {
        return (jumlahHasil == null ? 0 : jumlahHasil) - jumlahRencana;
    }
}
