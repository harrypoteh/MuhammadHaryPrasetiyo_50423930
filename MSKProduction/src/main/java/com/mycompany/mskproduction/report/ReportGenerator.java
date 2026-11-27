package com.mycompany.mskproduction.report;

import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.model.Session;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import net.sf.jasperreports.view.JasperViewer;
import org.springframework.stereotype.Component;

/**
 * Komponen pengolah laporan JasperReports pada aplikasi MSK Production.
 *
 * <p>Kelas ini ditandai anotasi {@link Component} sehingga objeknya dikelola
 * oleh container Spring dan dapat diambil dari GUI melalui
 * {@code ApplicationContextHolder.getBean(ReportGenerator.class)}.</p>
 *
 * <p>Lima desain laporan dipakai dan dibagi menjadi dua kelompok:</p>
 * <ul>
 *   <li><b>laporan akun</b> - {@code AkunReport.jrxml},
 *       {@code HakAksesReport.jrxml}, {@code StatistikAkunReport.jrxml};</li>
 *   <li><b>laporan produksi</b> - {@code LaporanHasilReport.jrxml},
 *       {@code LaporanProduksiReport.jrxml}.</li>
 * </ul>
 *
 * <p>Seluruh berkas dibaca dari folder {@code src/main/resources/report}
 * sehingga ikut terbawa ke dalam classpath ketika aplikasi dipaketkan menjadi
 * JAR. Laporan produksi memakai parameter {@code tanggal_awal} dan
 * {@code tanggal_akhir} agar dapat difilter per periode.</p>
 *
 * <p>Alur pengolahan laporan mengikuti tiga tahap standar JasperReports:</p>
 * <ol>
 *   <li><b>compile</b> - berkas {@code .jrxml} diubah menjadi objek
 *       {@link JasperReport} dan hasilnya disimpan di {@code cache} agar tidak
 *       dikompilasi berulang kali;</li>
 *   <li><b>fill</b> - laporan diisi data hasil query dari database aplikasi
 *       memakai koneksi milik kelas {@link Database}, sehingga laporan selalu
 *       membaca database yang sedang aktif;</li>
 *   <li><b>gabung &amp; ekspor</b> - seluruh halaman hasil isian disatukan
 *       dengan master report lalu ditampilkan lewat {@code JRViewer} /
 *       {@link JasperViewer} atau diekspor menjadi PDF, XLSX, dan HTML.</li>
 * </ol>
 */
@Component
public class ReportGenerator {

    /** Folder desain laporan di dalam classpath (folder resources). */
    private static final String REPORTS_DIR = "/report/";

    /** Desain laporan yang tersedia, sesuai urutan tampil pada combo pilihan. */
    private static final Map<String, String> DESAIN = new LinkedHashMap<>();

    /** Master report yang menyatukan seluruh desain beserta header/footer global. */
    private static final String MASTER = "GabunganReport.jrxml";

    /** Nama parameter master report untuk setiap desain yang digabungkan. */
    private static final Map<String, String> PARAMETER_SUB = new LinkedHashMap<>();

    static {
        DESAIN.put("AkunReport.jrxml", "Laporan Daftar Akun");
        DESAIN.put("HakAksesReport.jrxml", "Laporan Rekap Hak Akses");
        DESAIN.put("StatistikAkunReport.jrxml", "Laporan Statistik Akun");
        DESAIN.put("LaporanHasilReport.jrxml", "Laporan Hasil Produksi");
        DESAIN.put("LaporanProduksiReport.jrxml", "Laporan Rekap Produksi");

        PARAMETER_SUB.put("AkunReport.jrxml", "sub_akun");
        PARAMETER_SUB.put("HakAksesReport.jrxml", "sub_hak_akses");
        PARAMETER_SUB.put("StatistikAkunReport.jrxml", "sub_statistik");
        PARAMETER_SUB.put("LaporanHasilReport.jrxml", "sub_hasil");
        PARAMETER_SUB.put("LaporanProduksiReport.jrxml", "sub_produksi");
    }

    /**
     * Hasil kompilasi disimpan per nama desain. Pemakaian
     * {@link ConcurrentHashMap} membuat cache tetap aman bila laporan dimuat
     * dari beberapa thread sekaligus.
     */
    private final Map<String, JasperReport> cache = new ConcurrentHashMap<>();

    /** Nama berkas desain yang tersedia, dipakai untuk mengisi combo pilihan. */
    public List<String> daftarDesain() {
        return new ArrayList<>(DESAIN.keySet());
    }

    /** Judul yang ditampilkan pada combo pilihan desain. */
    public String judulDesain(String namaDesain) {
        return DESAIN.getOrDefault(namaDesain, namaDesain);
    }

    /**
     * Menandakan apakah sebuah desain memakai filter tanggal produksi.
     * Hanya laporan produksi yang memiliki parameter {@code tanggal_awal} dan
     * {@code tanggal_akhir}.
     */
    public boolean butuhRentangTanggal(String namaDesain) {
        return namaDesain != null && namaDesain.startsWith("Laporan");
    }

    /**
     * Mengompilasi desain laporan. Hasilnya di-cache supaya pemanggilan
     * berikutnya tidak perlu mengompilasi ulang.
     */
    public JasperReport kompilasi(String namaDesain) throws JRException {
        JasperReport tersimpan = cache.get(namaDesain);
        if (tersimpan != null) {
            return tersimpan;
        }
        try (InputStream input = ReportGenerator.class.getResourceAsStream(REPORTS_DIR + namaDesain)) {
            if (input == null) {
                throw new JRException("Desain laporan " + REPORTS_DIR + namaDesain
                        + " tidak ditemukan di dalam aplikasi.");
            }
            JasperReport report = JasperCompileManager.compileReport(input);
            cache.put(namaDesain, report);
            return report;
        } catch (java.io.IOException ex) {
            throw new JRException("Gagal membaca desain laporan: " + ex.getMessage(), ex);
        }
    }

    /**
     * Parameter umum yang dikirim ke setiap desain laporan.
     *
     * <p>Nilai {@code dicetak_oleh} diambil dari sesi login aktif sehingga
     * laporan mencantumkan nama administrator yang sedang memakainya.</p>
     *
     * <p>Rentang tanggal selalu disertakan. Desain laporan akun tidak memakai
     * parameter tersebut, dan JasperReports mengabaikan parameter yang tidak
     * dideklarasikan pada desain.</p>
     */
    private Map<String, Object> parameter(LocalDate from, LocalDate to) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("dicetak_oleh", Session.getNama());
        parameters.put("nama_database", Database.getDatabaseName());
        parameters.put("tanggal_cetak", new Date());
        parameters.put("tanggal_awal", java.sql.Date.valueOf(from));
        parameters.put("tanggal_akhir", java.sql.Date.valueOf(to));
        return parameters;
    }

    /** Parameter dengan rentang tanggal bawaan: awal bulan ini sampai hari ini. */
    private Map<String, Object> parameter() {
        return parameter(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    /** Mengisi satu desain laporan dengan data dari database aplikasi. */
    public JasperPrint isi(String namaDesain) throws JRException {
        return isi(namaDesain, LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    /**
     * Mengisi satu desain laporan dengan filter rentang tanggal.
     *
     * @param namaDesain nama berkas desain, misalnya
     *        {@code LaporanHasilReport.jrxml}
     * @param from tanggal awal periode (inklusif)
     * @param to   tanggal akhir periode (inklusif)
     */
    public JasperPrint isi(String namaDesain, LocalDate from, LocalDate to) throws JRException {
        JasperReport report = kompilasi(namaDesain);
        try (Connection connection = Database.getConnection()) {
            return JasperFillManager.fillReport(report, parameter(from, to), connection);
        } catch (SQLException ex) {
            throw new JRException("Gagal mengambil data laporan dari database.\n\n"
                    + "Periksa koneksi MySQL melalui menu Pengaturan Database.\n\n"
                    + ex.getMessage(), ex);
        }
    }

    /**
     * Menggabungkan seluruh desain menjadi satu dokumen.
     *
     * <p>Penggabungan memakai <b>master report</b> {@code GabunganReport.jrxml}
     * yang memuat lima subreport. Cara ini dipilih karena lebih andal
     * dibanding memindahkan objek halaman satu per satu: header, footer, dan
     * nomor halaman dihitung JasperReports untuk seluruh dokumen, sehingga
     * penomoran "Halaman X / Y" tidak mengulang dari satu pada setiap desain.
     * Koneksi database dioper ke subreport melalui parameter
     * {@code REPORT_CONNECTION}.</p>
     *
     * @return laporan gabungan yang siap ditampilkan atau diekspor
     */
    public JasperPrint buatGabungan() throws JRException {
        return buatGabungan(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    /**
     * Menggabungkan seluruh desain dengan filter rentang tanggal untuk laporan
     * produksi.
     *
     * @param from tanggal awal periode (inklusif)
     * @param to   tanggal akhir periode (inklusif)
     */
    public JasperPrint buatGabungan(LocalDate from, LocalDate to) throws JRException {
        Map<String, Object> parameters = parameter(from, to);

        // Setiap subreport menerima objek JasperReport hasil kompilasi, bukan
        // nama berkas, agar tetap terbaca ketika aplikasi berjalan dari JAR.
        for (Map.Entry<String, String> entry : PARAMETER_SUB.entrySet()) {
            parameters.put(entry.getValue(), kompilasi(entry.getKey()));
        }

        JasperReport master = kompilasi(MASTER);
        try (Connection connection = Database.getConnection()) {
            return JasperFillManager.fillReport(master, parameters, connection);
        } catch (SQLException ex) {
            throw new JRException("Gagal mengambil data laporan dari database.\n\n"
                    + "Periksa koneksi MySQL melalui menu Pengaturan Database.\n\n"
                    + ex.getMessage(), ex);
        }
    }

    /**
     * Menampilkan laporan gabungan pada jendela pratinjau {@link JasperViewer}.
     * Argumen {@code false} membuat aplikasi utama tidak ikut tertutup saat
     * jendela pratinjau ditutup.
     */
    public void generateGabunganReport() throws JRException {
        JasperViewer.viewReport(buatGabungan(), false);
    }

    /** Menyimpan laporan sebagai berkas PDF. */
    public void exportPdf(JasperPrint print, File target) throws JRException {
        JasperExportManager.exportReportToPdfFile(print, target.getAbsolutePath());
    }

    /**
     * Menghasilkan PDF laporan di dalam memori. Dipakai bila PDF perlu dikirim
     * lewat jaringan atau ditulis sendiri oleh pemanggil.
     */
    public byte[] pdfBytes(JasperPrint print) throws JRException {
        return JasperExportManager.exportReportToPdf(print);
    }

    /** Mengekspor laporan ke berkas Excel (.xlsx). */
    public void exportXlsx(JasperPrint print, File target) throws JRException {
        JRXlsxExporter exporter = new JRXlsxExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(target));

        SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
        configuration.setOnePagePerSheet(false);
        configuration.setDetectCellType(true);
        configuration.setWhitePageBackground(false);
        configuration.setRemoveEmptySpaceBetweenRows(true);
        exporter.setConfiguration(configuration);

        exporter.exportReport();
    }

    /** Mengekspor laporan ke berkas HTML. */
    public void exportHtml(JasperPrint print, File target) throws JRException {
        HtmlExporter exporter = new HtmlExporter();
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleHtmlExporterOutput(target));
        exporter.exportReport();
    }
}
