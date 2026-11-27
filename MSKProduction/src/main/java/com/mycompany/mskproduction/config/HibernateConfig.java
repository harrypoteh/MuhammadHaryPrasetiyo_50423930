package com.mycompany.mskproduction.config;

import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.model.Produk;
import com.mycompany.mskproduction.model.Produksi;
import com.mycompany.mskproduction.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Konfigurasi Hibernate ORM.
 *
 * <p>Hibernate dipakai sebagai lapisan ORM untuk operasi baca/tulis objek ke
 * tabel MySQL. {@link SessionFactory} dibangun secara programatik (tanpa
 * {@code persistence.xml}) dan memakai URL serta kredensial dari kelas
 * {@link Database}, sehingga pengaturan pada dialog "Pengaturan Database"
 * berlaku untuk JDBC maupun Hibernate.</p>
 *
 * <p>Skema tabel <b>tidak</b> dikelola Hibernate ({@code hbm2ddl.auto=none}).
 * Pembuatan tabel tetap dilakukan oleh {@code schema.sql} lewat
 * {@link Database#bootstrap()}, agar struktur database konsisten dengan
 * skrip import manual di folder {@code database/}.</p>
 */
public final class HibernateConfig {

    private HibernateConfig() {
    }

    /**
     * Membangun {@link SessionFactory} untuk entity aplikasi.
     *
     * <p>Entity yang dipetakan:</p>
     * <ul>
     *   <li>{@link User} - tabel {@code users} (login dan laporan akun);</li>
     *   <li>{@link Produk} - tabel {@code produk};</li>
     *   <li>{@link Produksi} - tabel {@code produksi}.</li>
     * </ul>
     */
    public static SessionFactory buildSessionFactory() {
        Configuration configuration = new Configuration();

        configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
        configuration.setProperty("hibernate.connection.url", Database.getJdbcUrl());
        configuration.setProperty("hibernate.connection.username", Database.getUser());
        configuration.setProperty("hibernate.connection.password", Database.getPassword());

        // Dialek dipilih otomatis oleh Hibernate, dibantu resolver khusus agar
        // MariaDB (yang dilaporkan driver MySQL sebagai versi 5.5.5) memakai
        // dialek dan nomor versi yang benar.
        configuration.setProperty("hibernate.dialect_resolvers",
                DialekMariaDbResolver.class.getName());

        // Skema dimiliki schema.sql, jadi Hibernate tidak mengubah struktur tabel.
        configuration.setProperty("hibernate.hbm2ddl.auto", "none");
        configuration.setProperty("hibernate.show_sql", "false");
        configuration.setProperty("hibernate.format_sql", "true");
        configuration.setProperty("hibernate.connection.pool_size", "5");

        configuration.addAnnotatedClass(User.class);
        configuration.addAnnotatedClass(Produk.class);
        configuration.addAnnotatedClass(Produksi.class);

        return configuration.buildSessionFactory();
    }
}
