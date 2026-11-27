package com.mycompany.mskproduction.config;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Konfigurasi inti aplikasi (padanan {@code @SpringBootApplication} pada
 * Spring Boot).
 *
 * <p>Kelas ini menandai titik masuk container Spring: seluruh kelas beranotasi
 * {@code @Component}/{@code @Repository} di paket {@code com.mycompany.mskproduction}
 * akan dipindai otomatis. Dua sumber akses data didaftarkan sebagai bean:</p>
 * <ul>
 *   <li>{@link JdbcTemplate} - untuk query laporan dan operasi JDBC ringan;</li>
 *   <li>{@link SessionFactory} Hibernate - untuk pemetaan objek ke tabel.</li>
 * </ul>
 *
 * <p>Anotasi {@link EnableAspectJAutoProxy} mengaktifkan pemrosesan aspek AOP.
 * Dengan begitu {@code LaporanLoggingAspect} dapat membungkus bean
 * {@code ReportGenerator} memakai proxy dinamis, sehingga setiap pemanggilan
 * method laporan otomatis dicatat durasinya.</p>
 *
 * <p>Catatan: proyek ini memakai <b>Spring Framework</b> (spring-context +
 * spring-jdbc + spring-aop), bukan Spring Boot. Karena itu tidak ada
 * auto-configuration, embedded server, maupun {@code SpringApplication.run()};
 * container dibuat manual lewat
 * {@link org.springframework.context.annotation.AnnotationConfigApplicationContext}.</p>
 */
@Configuration
@EnableAspectJAutoProxy
@ComponentScan(basePackages = "com.mycompany.mskproduction")
public class AppConfig {

    /**
     * JdbcTemplate memakai DataSource dari {@link DatabaseConfig} yang selalu
     * membaca konfigurasi terbaru dari kelas {@code Database}. Dengan begitu
     * perubahan pada dialog "Pengaturan Database" langsung berlaku tanpa
     * membuat ulang container Spring.
     */
    @Bean
    public JdbcTemplate jdbcTemplate() {
        return DatabaseConfig.getJdbcTemplate();
    }

    /**
     * SessionFactory Hibernate untuk entity aplikasi.
     *
     * <p>Didaftarkan sebagai bean agar DAO berbasis Hibernate dapat menerimanya
     * lewat konstruktor (injection), sama seperti {@link JdbcTemplate}.</p>
     */
    @Bean(destroyMethod = "close")
    public SessionFactory sessionFactory() {
        return HibernateConfig.buildSessionFactory();
    }
}
