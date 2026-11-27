package com.mycompany.mskproduction.dao;

import com.mycompany.mskproduction.model.User;
import com.mycompany.mskproduction.util.PasswordUtil;
import java.util.List;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

/**
 * Akses data akun pengguna memakai <b>Hibernate ORM</b>.
 *
 * <p>Berbeda dengan DAO produksi yang memakai JDBC karena membutuhkan
 * transaksi stok yang eksplisit, DAO ini memakai {@link SessionFactory} agar
 * objek {@link User} dipetakan langsung ke tabel {@code users}. Kelas ini
 * ditandai {@link Repository} sehingga dikelola container Spring dan menerima
 * {@code SessionFactory} lewat konstruktor.</p>
 *
 * <p>Password selalu dibandingkan dalam bentuk hash SHA-256
 * ({@link PasswordUtil}); teks asli tidak pernah disimpan ke database.</p>
 */
@Repository
public class UserDAO {

    private final SessionFactory sessionFactory;

    public UserDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Memvalidasi login berdasarkan username dan hash password.
     *
     * @return akun yang cocok, atau {@code null} bila tidak ditemukan
     */
    public User authenticate(String username, String password) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "FROM User WHERE username = :username AND password = :password", User.class)
                    .setParameter("username", username.trim())
                    .setParameter("password", PasswordUtil.sha256(password))
                    .setMaxResults(1)
                    .uniqueResultOptional()
                    .orElse(null);
        }
    }

    /** Seluruh akun, diurutkan berdasarkan username. */
    public List<User> findAll() {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User ORDER BY username", User.class).getResultList();
        }
    }

    /** Jumlah akun terdaftar. */
    public long count() {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery("SELECT COUNT(*) FROM User", Long.class).getSingleResult();
        }
    }

    /** Mencari akun berdasarkan username (dipakai untuk mencegah duplikasi). */
    public User findByUsername(String username) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User WHERE username = :username", User.class)
                    .setParameter("username", username.trim())
                    .setMaxResults(1)
                    .uniqueResultOptional()
                    .orElse(null);
        }
    }

    /**
     * Menyimpan akun baru. Password di-hash sebelum disimpan.
     *
     * @return akun yang sudah tersimpan beserta id hasil generate database
     */
    public User simpan(User user, String passwordAsli) {
        user.setPassword(PasswordUtil.sha256(passwordAsli));
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.persist(user);
            session.getTransaction().commit();
            return user;
        }
    }

    /** Memperbarui data akun (nama dan hak akses). Password tidak diubah. */
    public void perbarui(User user) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.merge(user);
            session.getTransaction().commit();
        }
    }

    /** Menghapus akun berdasarkan id. */
    public void hapus(int id) {
        try (org.hibernate.Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
            }
            session.getTransaction().commit();
        }
    }
}
