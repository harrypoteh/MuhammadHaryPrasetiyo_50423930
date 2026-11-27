package com.mycompany.mskproduction.ui.panel;

import com.mycompany.mskproduction.dao.ProdukDAO;
import com.mycompany.mskproduction.dao.ProduksiDAO;
import com.mycompany.mskproduction.model.Produk;
import com.mycompany.mskproduction.model.Produksi;
import com.mycompany.mskproduction.model.Session;
import com.mycompany.mskproduction.ui.Refreshable;
import com.mycompany.mskproduction.ui.SimpleTableModel;
import com.mycompany.mskproduction.ui.StatusRenderer;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

/**
 * Halaman ringkasan setelah login.
 *
 * <p>Menampilkan empat angka utama (produk jadi, produksi berjalan, produksi
 * selesai bulan ini, dan total hasil bulan ini) serta dua tabel ringkas: stok
 * produk terendah dan kegiatan produksi terbaru.</p>
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final ProdukDAO produkDAO = new ProdukDAO();
    private final ProduksiDAO produksiDAO = new ProduksiDAO();

    private final JLabel produkValue = valueLabel();
    private final JLabel produkNote = Ui.muted("produk aktif");
    private final JLabel berjalanValue = valueLabel();
    private final JLabel berjalanNote = Ui.muted("sedang berjalan");
    private final JLabel selesaiValue = valueLabel();
    private final JLabel selesaiNote = Ui.muted("selesai bulan ini");
    private final JLabel hasilValue = valueLabel();
    private final JLabel hasilNote = Ui.muted("unit hasil bulan ini");

    private final SimpleTableModel stokModel = new SimpleTableModel("Kode", "Produk", "Stok", "Harga Jual");
    private final SimpleTableModel produksiModel = new SimpleTableModel("Kode", "Produk", "Rencana", "Status");
    private final JTable stokTable = Ui.table();
    private final JTable produksiTable = Ui.table();

    public DashboardPanel() {
        super(new BorderLayout(0, 18));
        setBackground(Ui.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.title("Dashboard"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.subtitle("Selamat datang, " + Session.getNama()
                + ". Berikut ringkasan produksi hari ini."));
        header.add(titles, BorderLayout.WEST);

        JButton refresh = Ui.secondaryButton("Segarkan");
        refresh.addActionListener(event -> refreshData());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(refresh);
        header.add(actions, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Produk Jadi", produkValue, produkNote, Ui.PRIMARY));
        stats.add(statCard("Produksi Berjalan", berjalanValue, berjalanNote, new Color(194, 120, 3)));
        stats.add(statCard("Produksi Selesai", selesaiValue, selesaiNote, new Color(37, 99, 235)));
        stats.add(statCard("Total Hasil", hasilValue, hasilNote, Ui.SUCCESS));

        stokTable.setModel(stokModel);
        stokTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        stokTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        stokTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        stokTable.getColumnModel().getColumn(3).setPreferredWidth(120);

        produksiTable.setModel(produksiModel);
        produksiTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        produksiTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        produksiTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        produksiTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        produksiTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());

        JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 0));
        bottom.setOpaque(false);
        bottom.add(tableCard("Stok Produk Terendah", "Produk yang perlu segera diproduksi kembali.", stokTable));
        bottom.add(tableCard("Produksi Terbaru", "Kegiatan produksi yang terakhir dicatat.", produksiTable));

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(stats, BorderLayout.NORTH);
        content.add(bottom, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        LocalDate from = LocalDate.now().withDayOfMonth(1);
        LocalDate to = LocalDate.now();
        try {
            produkValue.setText(String.valueOf(produkDAO.count()));

            List<Produksi> berjalan = produksiDAO.findBerjalan();
            berjalanValue.setText(String.valueOf(berjalan.size()));
            berjalanNote.setText(berjalan.isEmpty() ? "tidak ada antrean" : "sedang berjalan");

            selesaiValue.setText(String.valueOf(produksiDAO.countSelesai(from, to)));
            hasilValue.setText(String.valueOf(produksiDAO.sumHasil(from, to)));

            List<Produk> produk = produkDAO.findAll();
            produk.sort((kiri, kanan) -> kiri.getStok().compareTo(kanan.getStok()));
            List<Object[]> stokRows = new ArrayList<>();
            for (Produk item : produk) {
                if (stokRows.size() == 5) {
                    break;
                }
                stokRows.add(new Object[]{item.getKode(), item.getNama(),
                    Format.decimal(item.getStok()), Format.money(item.getHargaJual())});
            }
            stokModel.setRows(stokRows);

            List<Produksi> terbaru = produksiDAO.findAll(from, to);
            List<Object[]> produksiRows = new ArrayList<>();
            for (Produksi item : terbaru) {
                if (produksiRows.size() == 5) {
                    break;
                }
                produksiRows.add(new Object[]{item.getKode(), item.getNamaProduk(),
                    item.getJumlahRencana(), item.getStatus()});
            }
            produksiModel.setRows(produksiRows);
        } catch (SQLException ex) {
            Ui.showError(this, "Gagal memuat dashboard.\n" + ex.getMessage());
        }
    }

    private JLabel valueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(Ui.FONT.deriveFont(java.awt.Font.BOLD, 28));
        label.setForeground(Ui.TEXT);
        return label;
    }

    private JPanel statCard(String title, JLabel value, JLabel note, Color accent) {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(14, 0));
        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setPreferredSize(new java.awt.Dimension(5, 10));
        card.add(strip, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.muted(title));
        text.add(Box.createVerticalStrut(6));
        text.add(value);
        text.add(Box.createVerticalStrut(2));
        text.add(note);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel tableCard(String title, String subtitle, JTable table) {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(Ui.label(title));
        head.add(Box.createVerticalStrut(2));
        head.add(Ui.muted(subtitle));
        card.add(head, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        return card;
    }
}
