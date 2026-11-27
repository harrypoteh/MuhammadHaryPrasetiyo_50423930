package com.mycompany.mskproduction.ui.panel;

import com.mycompany.mskproduction.config.ApplicationContextHolder;
import com.mycompany.mskproduction.report.ReportGenerator;
import com.mycompany.mskproduction.report.StudioConnector;
import com.mycompany.mskproduction.ui.Refreshable;
import com.mycompany.mskproduction.ui.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;

/**
 * Halaman laporan: menampilkan pratinjau laporan JasperReports dan menyediakan
 * tombol ekspor, cetak, serta pembukaan desain di Jaspersoft Studio.
 *
 * <p>Bean {@link ReportGenerator} dan {@link StudioConnector} diambil dari
 * container Spring melalui {@link ApplicationContextHolder}. Karena
 * {@code ReportGenerator} adalah bean, pemanggilan method-nya melewati proxy
 * AOP sehingga durasi pembuatan laporan ikut tercatat pada log.</p>
 *
 * <p>Lima desain laporan tersedia: tiga laporan akun (data tabel
 * {@code users}) dan dua laporan produksi (hasil produksi dan rekap kegiatan
 * produksi). Laporan produksi memakai filter rentang tanggal, sedangkan
 * laporan akun tidak terpengaruh filter tersebut.</p>
 *
 * <p>Panel ini mendukung dua mode tampilan:</p>
 * <ul>
 *   <li><b>Lihat Semua Laporan</b> - kelima desain digabung menjadi satu
 *       dokumen memakai {@code buatGabungan(from, to)};</li>
 *   <li><b>desain tunggal</b> - combo pemilihan desain menentukan laporan mana
 *       yang diisi dan ditampilkan.</li>
 * </ul>
 */
public class ReportPanel extends JPanel implements Refreshable {

    private final ReportGenerator generator;
    private final StudioConnector studio;

    private final JPanel previewHolder = new JPanel(new BorderLayout());
    private final JLabel statusLabel = Ui.muted("Menyiapkan laporan...");
    private final JComboBox<String> desainCombo = Ui.comboBox();
    private final JSpinner fromSpinner = dateSpinner(LocalDate.now().withDayOfMonth(1));
    private final JSpinner toSpinner = dateSpinner(LocalDate.now());
    private final JButton semua = Ui.primaryButton("Lihat Semua Laporan");
    private final JButton refresh = Ui.secondaryButton("Muat Ulang");
    private final JButton exportPdf = Ui.secondaryButton("Ekspor PDF");
    private final JButton exportXlsx = Ui.secondaryButton("Ekspor Excel");
    private final JButton exportHtml = Ui.secondaryButton("Ekspor HTML");
    private final JButton print = Ui.secondaryButton("Cetak");
    private final JButton jasperViewer = Ui.secondaryButton("JasperViewer");
    private final JButton bukaStudio = Ui.secondaryButton("Buka di Jaspersoft Studio");

    private JasperPrint jasperPrint;

    /** Mode tampilan terakhir: seluruh desain digabung atau satu desain saja. */
    private boolean tampilkanSemua = true;

    public ReportPanel() {
        this.generator = ApplicationContextHolder.getBean(ReportGenerator.class);
        this.studio = ApplicationContextHolder.getBean(StudioConnector.class);

        setLayout(new BorderLayout());
        setBackground(Ui.BACKGROUND);

        add(createHeader(), BorderLayout.NORTH);
        add(createPreviewArea(), BorderLayout.CENTER);

        semua.addActionListener(event -> muatSemua());
        refresh.addActionListener(event -> muatDesainTerpilih());
        desainCombo.addActionListener(event -> muatDesainTerpilih());
        exportPdf.addActionListener(event -> ekspor(JenisBerkas.PDF));
        exportXlsx.addActionListener(event -> ekspor(JenisBerkas.XLSX));
        exportHtml.addActionListener(event -> ekspor(JenisBerkas.HTML));
        print.addActionListener(event -> cetak());
        bukaStudio.addActionListener(event -> bukaStudio());
        jasperViewer.addActionListener(event -> bukaJasperViewer());
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER),
                new EmptyBorder(18, 26, 14, 26)));
        header.setLayout(new BorderLayout(0, 10));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel badge = new JLabel("JASPERREPORTS");
        badge.setFont(Ui.FONT_BOLD.deriveFont(11f));
        badge.setForeground(Ui.PRIMARY);
        badge.setAlignmentX(LEFT_ALIGNMENT);
        badge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

        JLabel title = new JLabel("Laporan MSK Production");
        title.setFont(Ui.TITLE_FONT.deriveFont(21f));
        title.setForeground(Ui.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        // BoxLayout memberi lebar tepat sebesar preferred size, sehingga huruf
        // terakhir judul bisa terpotong. Maximum size yang lebar membuat label
        // mengisi seluruh ruang yang tersedia.
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel subtitle = new JLabel("Lima desain laporan dapat digabung menjadi satu dokumen, "
                + "data langsung dari database aplikasi.");
        subtitle.setFont(Ui.FONT_SMALL);
        subtitle.setForeground(Ui.MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        titles.add(badge);
        titles.add(Box.createVerticalStrut(4));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);

        // Baris tombol dipisah dari baris filter agar tidak berdesakan pada
        // lebar jendela minimum aplikasi.
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        for (String desain : generator.daftarDesain()) {
            desainCombo.addItem(desain);
        }
        desainCombo.setPreferredSize(new Dimension(220, 34));
        desainCombo.setToolTipText("Pilih desain laporan yang ingin ditampilkan");

        JLabel labelDesain = Ui.muted("Desain laporan:");
        labelDesain.setBorder(new EmptyBorder(8, 0, 0, 0));

        actions.add(semua);
        actions.add(labelDesain);
        actions.add(desainCombo);
        actions.add(refresh);
        actions.add(exportPdf);
        actions.add(exportXlsx);
        actions.add(exportHtml);
        actions.add(print);
        actions.add(jasperViewer);
        actions.add(bukaStudio);

        for (JButton button : new JButton[]{semua, refresh, exportPdf, exportXlsx, exportHtml, print,
            jasperViewer, bukaStudio}) {
            button.setBorder(new EmptyBorder(6, 10, 6, 10));
            button.setFont(Ui.FONT_BOLD.deriveFont(11.5f));
        }

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JLabel labelPeriode = Ui.muted("Periode laporan produksi:");
        labelPeriode.setBorder(new EmptyBorder(8, 0, 0, 0));
        filters.add(labelPeriode);
        filters.add(fromSpinner);
        filters.add(Ui.muted("s.d."));
        filters.add(toSpinner);

        JButton bulanIni = Ui.secondaryButton("Bulan Ini");
        bulanIni.setBorder(new EmptyBorder(6, 10, 6, 10));
        bulanIni.setFont(Ui.FONT_BOLD.deriveFont(11.5f));
        bulanIni.addActionListener(event -> {
            setDate(fromSpinner, LocalDate.now().withDayOfMonth(1));
            setDate(toSpinner, LocalDate.now());
            muatSemua();
        });
        filters.add(bulanIni);

        JButton tahunIni = Ui.secondaryButton("Tahun Ini");
        tahunIni.setBorder(new EmptyBorder(6, 10, 6, 10));
        tahunIni.setFont(Ui.FONT_BOLD.deriveFont(11.5f));
        tahunIni.addActionListener(event -> {
            setDate(fromSpinner, LocalDate.now().withDayOfYear(1));
            setDate(toSpinner, LocalDate.now());
            muatSemua();
        });
        filters.add(tahunIni);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setOpaque(false);
        statusBar.setBorder(new EmptyBorder(6, 2, 0, 2));
        statusBar.add(statusLabel, BorderLayout.WEST);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        actions.setAlignmentX(LEFT_ALIGNMENT);
        filters.setAlignmentX(LEFT_ALIGNMENT);
        statusBar.setAlignmentX(LEFT_ALIGNMENT);
        bawah.add(actions);
        bawah.add(Box.createVerticalStrut(4));
        bawah.add(filters);
        bawah.add(statusBar);

        header.add(titles, BorderLayout.NORTH);
        header.add(bawah, BorderLayout.CENTER);
        return header;
    }

    private JPanel createPreviewArea() {
        previewHolder.setBackground(new Color(241, 245, 249));
        previewHolder.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.BORDER));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Ui.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(14, 26, 20, 26));
        wrapper.add(previewHolder, BorderLayout.CENTER);
        return wrapper;
    }

    private static JSpinner dateSpinner(LocalDate date) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd-MM-yyyy"));
        spinner.setFont(Ui.FONT);
        spinner.setPreferredSize(new Dimension(110, 34));
        setDate(spinner, date);
        return spinner;
    }

    private static void setDate(JSpinner spinner, LocalDate date) {
        spinner.setValue(Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private static LocalDate dateOf(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /** Menampilkan seluruh desain laporan sebagai satu dokumen gabungan. */
    private void muatSemua() {
        LocalDate from = dateOf(fromSpinner);
        LocalDate to = dateOf(toSpinner);
        if (from.isAfter(to)) {
            Ui.showError(this, "Tanggal awal tidak boleh lebih besar dari tanggal akhir.");
            return;
        }
        tampilkanSemua = true;
        muat("Menggabungkan seluruh desain laporan dari database...",
                () -> generator.buatGabungan(from, to), "Laporan gabungan");
    }

    /** Menampilkan satu desain laporan sesuai pilihan pada combo. */
    private void muatDesainTerpilih() {
        Object terpilih = desainCombo.getSelectedItem();
        if (terpilih == null) {
            return;
        }
        String desain = terpilih.toString();
        LocalDate from = dateOf(fromSpinner);
        LocalDate to = dateOf(toSpinner);
        if (generator.butuhRentangTanggal(desain) && from.isAfter(to)) {
            Ui.showError(this, "Tanggal awal tidak boleh lebih besar dari tanggal akhir.");
            return;
        }
        tampilkanSemua = false;
        muat("Menyiapkan " + generator.judulDesain(desain) + "...",
                () -> generator.isi(desain, from, to), generator.judulDesain(desain));
    }

    /**
     * Memuat ulang laporan yang sedang tampil.
     *
     * <p>Dipanggil otomatis oleh {@code WorkspacePanel} setiap kali menu
     * laporan dibuka, sehingga pratinjau selalu memakai data terbaru tanpa
     * pengguna harus menekan tombol "Muat Ulang".</p>
     */
    @Override
    public void refreshData() {
        if (tampilkanSemua) {
            muatSemua();
        } else {
            muatDesainTerpilih();
        }
    }

    /**
     * Mengisi laporan di background agar antarmuka tidak membeku.
     *
     * @param pesan teks status selama proses berjalan
     * @param pekerjaan pekerjaan berat yang menghasilkan {@link JasperPrint}
     * @param judul judul yang ditampilkan setelah laporan siap
     */
    private void muat(String pesan, PekerjaanLaporan pekerjaan, String judul) {
        setBusy(true);
        statusLabel.setText(pesan);

        new SwingWorker<JasperPrint, Void>() {
            @Override
            protected JasperPrint doInBackground() throws Exception {
                return pekerjaan.jalankan();
            }

            @Override
            protected void done() {
                try {
                    jasperPrint = get();
                    previewHolder.removeAll();
                    previewHolder.add(new JRViewer(jasperPrint), BorderLayout.CENTER);
                    previewHolder.revalidate();
                    previewHolder.repaint();
                    statusLabel.setText(judul + " siap. Jumlah halaman: " + jasperPrint.getPages().size());
                    setBusy(false);
                } catch (Exception ex) {
                    showFailure(ex);
                }
            }
        }.execute();
    }

    /** Pekerjaan pembuatan laporan yang dapat dilempar ke {@link SwingWorker}. */
    private interface PekerjaanLaporan {
        JasperPrint jalankan() throws Exception;
    }

    private void showFailure(Exception ex) {
        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
        String message = cause.getMessage() == null ? cause.toString() : cause.getMessage();

        previewHolder.removeAll();
        JLabel error = new JLabel("<html><body style='width:520px'>"
                + "<b>Laporan gagal dibuat.</b><br><br>"
                + message.replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>")
                + "</body></html>");
        error.setFont(Ui.FONT);
        error.setForeground(Ui.DANGER);
        error.setBorder(new EmptyBorder(24, 24, 24, 24));
        previewHolder.add(error, BorderLayout.NORTH);
        previewHolder.revalidate();
        previewHolder.repaint();

        statusLabel.setText("Laporan gagal dibuat.");
        setBusy(false);
    }

    private void setBusy(boolean busy) {
        semua.setEnabled(!busy);
        exportPdf.setEnabled(!busy);
        exportXlsx.setEnabled(!busy);
        exportHtml.setEnabled(!busy);
        print.setEnabled(!busy);
        refresh.setEnabled(!busy);
        bukaStudio.setEnabled(!busy);
        jasperViewer.setEnabled(!busy);
        desainCombo.setEnabled(!busy);
        fromSpinner.setEnabled(!busy);
        toSpinner.setEnabled(!busy);
    }

    /** Jenis berkas hasil ekspor laporan. */
    private enum JenisBerkas {
        PDF("pdf", "Berkas PDF (*.pdf)"),
        XLSX("xlsx", "Berkas Excel (*.xlsx)"),
        HTML("html", "Berkas HTML (*.html)");

        private final String ekstensi;
        private final String deskripsi;

        JenisBerkas(String ekstensi, String deskripsi) {
            this.ekstensi = ekstensi;
            this.deskripsi = deskripsi;
        }
    }

    private void ekspor(JenisBerkas jenis) {
        if (jasperPrint == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan laporan sebagai " + jenis.name());
        String base = "Laporan-MSK-" + new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        chooser.setSelectedFile(new File(base + "." + jenis.ekstensi));
        chooser.setFileFilter(new FileNameExtensionFilter(jenis.deskripsi, jenis.ekstensi));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File target = chooser.getSelectedFile();
        String akhiran = "." + jenis.ekstensi;
        if (!target.getName().toLowerCase().endsWith(akhiran)) {
            target = new File(target.getParentFile(), target.getName() + akhiran);
        }

        final File file = target;
        try {
            switch (jenis) {
                case PDF -> generator.exportPdf(jasperPrint, file);
                case XLSX -> generator.exportXlsx(jasperPrint, file);
                case HTML -> generator.exportHtml(jasperPrint, file);
            }
            int open = JOptionPane.showConfirmDialog(this,
                    "Laporan berhasil disimpan:\n" + file.getAbsolutePath() + "\n\nBuka berkasnya sekarang?",
                    "Ekspor Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (open == JOptionPane.YES_OPTION && java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            Ui.showError(this, "Gagal mengekspor laporan.\n\n" + ex.getMessage());
        }
    }

    /**
     * Membuka laporan yang sedang tampil pada jendela pratinjau JasperViewer.
     *
     * <p>Pratinjau di dalam panel memakai {@link JRViewer}, sedangkan
     * JasperViewer adalah jendela mandiri milik pustaka JasperReports. Tombol
     * ini menunjukkan bahwa laporan yang sama dapat dibuka lewat kedua cara
     * tersebut.</p>
     */
    private void bukaJasperViewer() {
        if (jasperPrint == null) {
            return;
        }
        net.sf.jasperreports.view.JasperViewer.viewReport(jasperPrint, false);
        statusLabel.setText("Laporan dibuka pada jendela JasperViewer.");
    }

    private void cetak() {
        if (jasperPrint == null) {
            return;
        }
        try {
            net.sf.jasperreports.engine.JasperPrintManager.printReport(jasperPrint, true);
        } catch (Exception ex) {
            Ui.showError(this, "Gagal mencetak laporan.\n\n" + ex.getMessage());
        }
    }

    /** Membuka desain yang sedang dipilih pada aplikasi Jaspersoft Studio. */
    private void bukaStudio() {
        Object terpilih = desainCombo.getSelectedItem();
        if (terpilih == null) {
            return;
        }
        String desain = terpilih.toString();
        try {
            studio.bukaDiStudio(desain);
            statusLabel.setText("Desain " + desain + " dibuka di Jaspersoft Studio.");
        } catch (Exception ex) {
            Ui.showError(this, "Gagal membuka Jaspersoft Studio.\n\n" + ex.getMessage());
        }
    }
}
