package com.mycompany.mskproduction.ui.panel;

import com.mycompany.mskproduction.dao.ProduksiDAO;
import com.mycompany.mskproduction.model.Produksi;
import com.mycompany.mskproduction.service.ProductionService;
import com.mycompany.mskproduction.ui.BasePage;
import com.mycompany.mskproduction.ui.SimpleTableModel;
import com.mycompany.mskproduction.ui.StatusRenderer;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.ui.dialog.HasilProduksiDialog;
import com.mycompany.mskproduction.ui.dialog.ProduksiDialog;
import com.mycompany.mskproduction.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;

/**
 * Halaman pengelolaan produksi.
 *
 * <p>Menampilkan seluruh kegiatan produksi pada rentang tanggal, memulai
 * produksi baru, mencatat hasil produksi, dan menghapus data produksi. Karena
 * aplikasi hanya memakai tiga tabel, semua kegiatan yang sebelumnya tersebar di
 * menu Proses Produksi, Hasil Produksi, dan Laporan Produksi digabung di
 * sini.</p>
 */
public class ProduksiPanel extends BasePage {

    private final ProduksiDAO produksiDAO = new ProduksiDAO();
    private final ProductionService service = new ProductionService();
    private final SimpleTableModel model = new SimpleTableModel(
            "Kode", "Produk", "Rencana", "Hasil", "Selisih", "Mulai", "Selesai", "Status", "Catatan");
    private final JTable table = Ui.table();
    private final JSpinner fromSpinner = dateSpinner(LocalDate.now().withDayOfMonth(1));
    private final JSpinner toSpinner = dateSpinner(LocalDate.now());
    private final JButton selesaiButton = Ui.primaryButton("Catat Hasil");
    private final JButton deleteButton = Ui.dangerButton("Hapus");
    private final JLabel summaryLabel = new JLabel("Belum ada data produksi pada periode ini.");
    private final List<Produksi> data = new ArrayList<>();

    public ProduksiPanel() {
        super("Produksi", "Catat kegiatan produksi, selesaikan hasil, dan pantau riwayatnya.");

        JButton mulaiButton = Ui.primaryButton("+ Mulai Produksi");
        mulaiButton.addActionListener(event -> mulaiProduksi());
        addAction(mulaiButton);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(Ui.muted("Dari"));
        filters.add(fromSpinner);
        filters.add(Ui.muted("Sampai"));
        filters.add(toSpinner);
        JButton tampilkan = Ui.secondaryButton("Tampilkan");
        tampilkan.addActionListener(event -> loadData());
        filters.add(tampilkan);
        JButton bulanIni = Ui.secondaryButton("Bulan Ini");
        bulanIni.addActionListener(event -> {
            setDate(fromSpinner, LocalDate.now().withDayOfMonth(1));
            setDate(toSpinner, LocalDate.now());
            loadData();
        });
        filters.add(bulanIni);

        JButton refresh = Ui.secondaryButton("Segarkan");
        refresh.addActionListener(event -> loadData());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(refresh);
        right.add(selesaiButton);
        right.add(deleteButton);

        JPanel toolbar = toolbarPanel();
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        table.setModel(model);
        // Lebar kolom disesuaikan agar seluruh isi terbaca tanpa terpotong.
        int[] widths = {85, 150, 65, 55, 55, 125, 125, 90, 145};
        for (int index = 0; index < widths.length; index++) {
            table.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
        }
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());

        summaryLabel.setFont(Ui.FONT_BOLD);
        summaryLabel.setForeground(Ui.PRIMARY_DARK);

        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        card.add(summaryLabel, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);

        selesaiButton.setEnabled(false);
        deleteButton.setEnabled(false);
        selesaiButton.addActionListener(event -> catatHasil());
        deleteButton.addActionListener(event -> deleteSelected());
        table.getSelectionModel().addListSelectionListener(event -> updateButtons());

        loadData();
    }

    @Override
    public void refreshData() {
        loadData();
    }

    private static JSpinner dateSpinner(LocalDate date) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd-MM-yyyy"));
        spinner.setFont(Ui.FONT);
        setDate(spinner, date);
        return spinner;
    }

    private static void setDate(JSpinner spinner, LocalDate date) {
        spinner.setValue(Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private static LocalDate dateOf(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void loadData() {
        LocalDate from = dateOf(fromSpinner);
        LocalDate to = dateOf(toSpinner);
        if (from.isAfter(to)) {
            Ui.showError(this, "Tanggal awal tidak boleh lebih besar dari tanggal akhir.");
            return;
        }
        try {
            List<Produksi> items = produksiDAO.findAll(from, to);
            data.clear();
            data.addAll(items);
            List<Object[]> rows = new ArrayList<>();
            int totalRencana = 0;
            int totalHasil = 0;
            int berjalan = 0;
            for (Produksi item : items) {
                int hasil = item.getJumlahHasil() == null ? 0 : item.getJumlahHasil();
                totalRencana += item.getJumlahRencana();
                totalHasil += hasil;
                if (item.isBerjalan()) {
                    berjalan++;
                }
                rows.add(new Object[]{
                    item.getKode(),
                    item.getNamaProduk(),
                    item.getJumlahRencana(),
                    item.getJumlahHasil() == null ? "-" : hasil,
                    item.getJumlahHasil() == null ? "-" : (item.getSelisih() > 0 ? "+" : "") + item.getSelisih(),
                    Format.dateTime(item.getTanggalMulai()),
                    Format.dateTime(item.getTanggalSelesai()),
                    item.getStatus(),
                    item.getCatatan() == null ? "" : item.getCatatan()
                });
            }
            model.setRows(rows);
            summaryLabel.setText(items.isEmpty()
                    ? "Belum ada data produksi pada periode ini."
                    : items.size() + " kegiatan produksi  •  " + berjalan + " berjalan  •  "
                    + "Total rencana: " + totalRencana + " unit  •  Total hasil: " + totalHasil + " unit");
            updateButtons();
        } catch (SQLException ex) {
            Ui.showError(this, "Gagal memuat data produksi.\n" + ex.getMessage());
        }
    }

    private void updateButtons() {
        int row = table.getSelectedRow();
        boolean selected = row >= 0 && row < data.size();
        deleteButton.setEnabled(selected);
        selesaiButton.setEnabled(selected && data.get(row).isBerjalan());
    }

    private void mulaiProduksi() {
        ProduksiDialog dialog = new ProduksiDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            Ui.showInfo(this, "Produksi " + dialog.getKodeProduksi() + " berhasil dicatat.\n"
                    + "Statusnya BERJALAN sampai hasil produksi dicatat.");
            loadData();
        }
    }

    private void catatHasil() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            return;
        }
        Produksi terpilih = data.get(row);
        if (!terpilih.isBerjalan()) {
            Ui.showInfo(this, "Produksi " + terpilih.getKode() + " sudah selesai.");
            return;
        }
        try {
            List<Produksi> berjalan = produksiDAO.findBerjalan();
            if (berjalan.isEmpty()) {
                Ui.showInfo(this, "Tidak ada produksi yang sedang berjalan.");
                return;
            }
            HasilProduksiDialog dialog = new HasilProduksiDialog(
                    SwingUtilities.getWindowAncestor(this), berjalan);
            // Pilih baris yang sedang disorot agar pengguna tidak perlu memilih
            // ulang pada combo dialog.
            dialog.pilihProduksi(terpilih.getId());
            dialog.setVisible(true);
            if (dialog.getProduksiId() == null || dialog.getHasil() == null) {
                return;
            }
            service.selesaikanProduksi(dialog.getProduksiId(), dialog.getHasil());
            Ui.showInfo(this, "Hasil produksi berhasil dicatat.\nStok produk jadi bertambah "
                    + dialog.getHasil() + " unit.");
            loadData();
        } catch (SQLException ex) {
            Ui.showError(this, "Gagal mencatat hasil produksi.\n" + ex.getMessage());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            Ui.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            return;
        }
        Produksi item = data.get(row);
        if (!Ui.confirm(this, "Hapus data produksi " + item.getKode() + "?\n"
                + "Stok produk yang sudah bertambah tidak dikurangi kembali.")) {
            return;
        }
        try {
            produksiDAO.delete(item.getId());
            loadData();
        } catch (SQLException ex) {
            Ui.showError(this, "Gagal menghapus data produksi.\n" + ex.getMessage());
        }
    }
}
