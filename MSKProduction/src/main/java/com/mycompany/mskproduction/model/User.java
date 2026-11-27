package com.mycompany.mskproduction.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Akun pengguna aplikasi (tabel {@code users}).
 *
 * <p>Dipetakan sebagai entity Hibernate sehingga dapat dibaca dan ditulis
 * lewat {@code org.hibernate.Session}. Kelas ini juga dipakai sebagai objek
 * sesi login pada {@link Session}.</p>
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 64)
    private String password;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "role", nullable = false, length = 20)
    private String role;

    public User() {
    }

    public User(int id, String username, String nama, String role) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Hash SHA-256 password. Kolom ini sengaja tidak diikutkan pada laporan
     * maupun tampilan antarmuka.
     */
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getInisial() {
        if (nama == null || nama.isBlank()) {
            return "A";
        }
        return nama.substring(0, 1).toUpperCase();
    }

    @Override
    public String toString() {
        return username + " - " + nama;
    }
}
