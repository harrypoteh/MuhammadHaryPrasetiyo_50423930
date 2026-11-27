package com.mycompany.mskproduction.config;

import org.springframework.context.ApplicationContext;

/**
 * Menyimpan {@link ApplicationContext} secara statis agar bisa diakses dari
 * kelas Swing yang dibuat langsung dengan {@code new} (bukan sebagai bean).
 *
 * <p>Padanan {@code ApplicationContextHolder} pada pola Spring Boot di aplikasi
 * desktop: komponen Swing berada di luar container Spring, sehingga butuh titik
 * akses global untuk mengambil bean seperti DAO.</p>
 */
public final class ApplicationContextHolder {

    private static ApplicationContext applicationContext;

    private ApplicationContextHolder() {
    }

    public static void setApplicationContext(ApplicationContext context) {
        applicationContext = context;
    }

    public static ApplicationContext getApplicationContext() {
        if (applicationContext == null) {
            throw new IllegalStateException(
                    "ApplicationContext belum diinisialisasi. "
                    + "Pastikan MSKProduction.main() sudah dijalankan.");
        }
        return applicationContext;
    }

    /**
     * Mengambil bean berdasarkan tipe.
     */
    public static <T> T getBean(Class<T> type) {
        return getApplicationContext().getBean(type);
    }
}
