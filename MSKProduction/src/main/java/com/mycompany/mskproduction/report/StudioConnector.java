package com.mycompany.mskproduction.report;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import org.springframework.stereotype.Component;

/**
 * Jembatan antara aplikasi dan Jaspersoft Studio.
 *
 * <p>Desain laporan {@code .jrxml} sebenarnya dapat disunting langsung dengan
 * editor teks, tetapi Jaspersoft Studio memberi pratinjau visual sehingga
 * perubahan tata letak lebih mudah diperiksa. Kelas ini membuka berkas desain
 * pada aplikasi tersebut lewat {@link ProcessBuilder}.</p>
 *
 * <p>Lokasi pemasangan Jaspersoft Studio dibaca dari berkas
 * {@code /studio/studio.properties} agar dapat diubah tanpa mengompilasi ulang
 * program. Nilainya juga dapat ditimpa lewat system property
 * {@code msk.studio.path}, misalnya ketika aplikasi dijalankan dari NetBeans
 * dengan parameter VM:</p>
 *
 * <pre>
 * -Dmsk.studio.path="D:/Tools/Jaspersoft Studio"
 * </pre>
 */
@Component
public class StudioConnector {

    /** Berkas konfigurasi lokasi Jaspersoft Studio di dalam classpath. */
    private static final String CONFIG_RESOURCE = "/studio/studio.properties";

    /** Nama system property yang menimpa nilai pada berkas konfigurasi. */
    private static final String OVERRIDE_PROPERTY = "msk.studio.path";

    /** Nama berkas executable Jaspersoft Studio di Windows. */
    private static final String EXECUTABLE = "Jaspersoft Studio.exe";

    /** Nama executable alternatif yang dipakai sebagian versi pemasangan. */
    private static final String[] EXECUTABLE_ALTERNATIF = {"Studio.exe", "Jaspersoft Studio.exe"};

    /** Folder desain laporan pada saat aplikasi dijalankan dari NetBeans. */
    private static final String SUMBER_DESAIN = "src/main/resources/report";

    /**
     * Membaca lokasi pemasangan Jaspersoft Studio.
     *
     * <p>Urutan pembacaan: system property {@code msk.studio.path}, lalu nilai
     * {@code studio.path} pada berkas konfigurasi, dan terakhir lokasi
     * pemasangan bawaan.</p>
     */
    public String getStudioPath() {
        String dariSystem = System.getProperty(OVERRIDE_PROPERTY);
        if (dariSystem != null && !dariSystem.isBlank()) {
            return dariSystem.trim();
        }

        Properties properties = new Properties();
        try (InputStream input = StudioConnector.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException ex) {
            System.err.println("Gagal membaca konfigurasi Jaspersoft Studio: " + ex.getMessage());
        }
        return properties.getProperty("studio.path", "").trim();
    }

    /**
     * Berkas executable Jaspersoft Studio sesuai konfigurasi.
     *
     * <p>Beberapa versi pemasangan memberi nama berkas {@code Studio.exe},
     * sebagian lain {@code Jaspersoft Studio.exe}. Keduanya diperiksa agar
     * konfigurasi tidak perlu disesuaikan per versi.</p>
     */
    public File getStudioExecutable() {
        String path = getStudioPath();
        if (path.isBlank()) {
            return null;
        }
        for (String nama : EXECUTABLE_ALTERNATIF) {
            File kandidat = Paths.get(path, nama).toFile();
            if (kandidat.isFile()) {
                return kandidat;
            }
        }
        // Bila tidak satu pun ditemukan, kembalikan kandidat pertama agar pesan
        // kesalahan menyebut lokasi yang diharapkan.
        return Paths.get(path, EXECUTABLE).toFile();
    }

    /** Menandakan apakah Jaspersoft Studio benar-benar terpasang di komputer. */
    public boolean studioTersedia() {
        File executable = getStudioExecutable();
        return executable != null && executable.isFile();
    }

    /**
     * Mencari berkas desain laporan pada sistem berkas.
     *
     * <p>Saat dijalankan dari NetBeans, berkas desain masih berada di folder
     * {@code src/main/resources/report}. Setelah aplikasi dipaketkan menjadi
     * JAR, berkas tersebut hanya ada di dalam classpath, sehingga isinya
     * disalin lebih dulu ke folder sementara agar dapat dibuka oleh Jaspersoft
     * Studio.</p>
     */
    public File cariDesain(String namaDesain) throws IOException {
        Path sumber = Paths.get(SUMBER_DESAIN, namaDesain);
        if (Files.isRegularFile(sumber)) {
            return sumber.toAbsolutePath().toFile();
        }

        try (InputStream input = StudioConnector.class.getResourceAsStream("/report/" + namaDesain)) {
            if (input == null) {
                throw new IOException("Desain laporan " + namaDesain + " tidak ditemukan.");
            }
            Path sementara = Files.createTempDirectory("msk-report");
            Path target = sementara.resolve(namaDesain);
            Files.copy(input, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return target.toFile();
        }
    }

    /**
     * Membuka desain laporan pada Jaspersoft Studio.
     *
     * <p>Sebelum menjalankan proses, method ini memeriksa keberadaan
     * executable Studio dan berkas {@code .jrxml}. Bila salah satunya tidak
     * ada, {@link IOException} dilempar dengan pesan yang mudah dipahami
     * pengguna.</p>
     */
    public void bukaDiStudio(String namaDesain) throws IOException {
        File executable = getStudioExecutable();
        if (executable == null || !executable.isFile()) {
            throw new IOException("Jaspersoft Studio tidak ditemukan pada lokasi berikut:\n"
                    + (getStudioPath().isBlank() ? "(belum diatur)" : getStudioPath())
                    + "\n\nPeriksa nilai studio.path pada berkas studio.properties "
                    + "atau jalankan aplikasi dengan -D" + OVERRIDE_PROPERTY + "=<folder Studio>.");
        }

        File desain = cariDesain(namaDesain);
        if (!desain.isFile()) {
            throw new IOException("Berkas desain " + namaDesain + " tidak ditemukan.");
        }

        new ProcessBuilder(executable.getAbsolutePath(), desain.getAbsolutePath()).start();
    }
}
