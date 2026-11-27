package com.mycompany.mskproduction;

import com.mycompany.mskproduction.config.AppConfig;
import com.mycompany.mskproduction.config.ApplicationContextHolder;
import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.ui.AppFrame;
import com.mycompany.mskproduction.ui.Ui;
import javax.swing.SwingUtilities;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Entry point aplikasi MSK Production.
 *
 * <p>Aplikasi desktop Java Swing untuk pengelolaan produksi roti: produk jadi,
 * pencatatan produksi, hasil produksi, serta laporan JasperReports. Modul akun
 * (login admin) memakai database yang sama dengan modul produksi. Database
 * hanya terdiri atas tiga tabel: {@code users}, {@code produk}, dan
 * {@code produksi}.</p>
 *
 * <p>Urutan startup:</p>
 * <ol>
 *   <li>pasang tema FlatLaf;</li>
 *   <li>siapkan database (dibuat otomatis bila belum ada) melalui
 *       {@link Database#bootstrap()};</li>
 *   <li>buat container Spring dari {@link AppConfig} agar bean
 *       {@code JdbcTemplate}, {@code SessionFactory} Hibernate,
 *       {@code UserDAO}, dan {@code ReportGenerator} siap dipakai;</li>
 *   <li>simpan context ke {@link ApplicationContextHolder} supaya dapat
 *       diakses komponen Swing yang dibuat dengan {@code new};</li>
 *   <li>tampilkan {@link AppFrame} di Event Dispatch Thread.</li>
 * </ol>
 */
public class MSKProduction {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.applyLookAndFeel();

            try {
                Database.bootstrap();
            } catch (Exception ex) {
                // Aplikasi tetap dijalankan agar pengguna dapat membuka
                // "Pengaturan Database" dan memperbaiki konfigurasi koneksi.
                System.err.println("Database belum siap: " + ex.getMessage());
            }

            AnnotationConfigApplicationContext context =
                    new AnnotationConfigApplicationContext(AppConfig.class);
            ApplicationContextHolder.setApplicationContext(context);

            // Tutup container Spring (termasuk SessionFactory Hibernate) saat
            // aplikasi dihentikan agar koneksi database tidak menggantung.
            Runtime.getRuntime().addShutdownHook(new Thread(context::close));

            new AppFrame().setVisible(true);
        });
    }
}
