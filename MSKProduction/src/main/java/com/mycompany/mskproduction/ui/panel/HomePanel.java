package com.mycompany.mskproduction.ui.panel;

import com.mycompany.mskproduction.db.Database;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.ui.dialog.DatabaseDialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/**
 * Halaman awal aplikasi.
 *
 * <p>Menampilkan identitas aplikasi, ringkasan fitur, dan status koneksi
 * database. Dari halaman ini pengguna dapat membuka form login atau mengubah
 * pengaturan koneksi MySQL.</p>
 *
 * <p>Halaman ini bukan jendela tersendiri, melainkan salah satu kartu di dalam
 * {@code AppFrame}, sehingga perpindahan halaman tidak membuka jendela baru.</p>
 */
public class HomePanel extends JPanel {

    /** Navigasi yang disediakan halaman awal untuk jendela induk. */
    public interface PanelNavigator {
        void onShowLogin();
        void onShowDatabaseDialog();
    }

    private final PanelNavigator navigator;
    private final JLabel statusDot = new JLabel("\u25CF");
    private final JLabel statusTitle = new JLabel("Memeriksa database...");
    private final JLabel statusDetail = new JLabel(Database.getDescription());
    private final JLabel statusHint = new JLabel(" ");

    public HomePanel(PanelNavigator navigator) {
        this.navigator = navigator;
        setLayout(new BorderLayout());
        add(createHero(), BorderLayout.WEST);
        add(createWelcome(), BorderLayout.CENTER);
    }

    /** Kolom kiri: identitas aplikasi dan daftar fitur utama. */
    private JPanel createHero() {
        JPanel hero = new JPanel();
        hero.setBackground(Ui.SIDEBAR);
        hero.setPreferredSize(new Dimension(430, 0));
        hero.setBorder(new EmptyBorder(42, 42, 34, 38));
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("MSK");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel production = new JLabel("PRODUCTION");
        production.setFont(new Font("Segoe UI", Font.BOLD, 13));
        production.setForeground(new Color(251, 191, 36));
        production.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tagline = new JLabel("Bakery Production System");
        tagline.setFont(Ui.FONT);
        tagline.setForeground(new Color(168, 162, 158));
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(logo);
        hero.add(production);
        hero.add(Box.createVerticalStrut(4));
        hero.add(tagline);
        hero.add(Box.createVerticalStrut(46));

        JLabel headline = new JLabel("<html>Produksi roti lebih rapi,<br>stok lebih terkontrol.</html>");
        headline.setFont(new Font("Segoe UI", Font.BOLD, 25));
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(headline);
        hero.add(Box.createVerticalStrut(14));

        JLabel description = new JLabel("<html>Kelola produk jadi dan catat kegiatan produksi "
                + "roti dalam satu aplikasi desktop terintegrasi.</html>");
        description.setFont(Ui.FONT);
        description.setForeground(new Color(214, 211, 209));
        description.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(description);
        hero.add(Box.createVerticalStrut(30));

        String[] features = {
            "Manajemen produk jadi beserta stoknya",
            "Pencatatan kegiatan produksi dan hasilnya",
            "Stok produk bertambah otomatis saat produksi selesai",
            "Laporan JasperReports siap cetak"
        };
        for (String feature : features) {
            hero.add(featureRow(feature));
            hero.add(Box.createVerticalStrut(10));
        }

        hero.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("<html>Laboratorium Informatika<br>Universitas Gunadarma &bull; 2026</html>");
        footer.setFont(Ui.FONT_SMALL);
        footer.setForeground(new Color(120, 113, 108));
        footer.setAlignmentX(LEFT_ALIGNMENT);
        hero.add(footer);
        return hero;
    }

    private JPanel featureRow(String text) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel bullet = new JLabel("\u25AA");
        bullet.setFont(new Font("Segoe UI", Font.BOLD, 15));
        bullet.setForeground(new Color(251, 191, 36));
        JLabel label = new JLabel(text);
        label.setFont(Ui.FONT);
        label.setForeground(new Color(231, 229, 228));
        row.add(bullet, BorderLayout.WEST);
        row.add(label, BorderLayout.CENTER);
        return row;
    }

    /** Kolom kanan: ajakan masuk, pengaturan database, dan status koneksi. */
    private JPanel createWelcome() {
        JPanel welcome = new JPanel();
        welcome.setBackground(Color.WHITE);
        welcome.setBorder(new EmptyBorder(48, 54, 34, 54));
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));

        welcome.add(Box.createVerticalGlue());

        JLabel badge = new JLabel("SISTEM PRODUKSI ROTI");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(Ui.PRIMARY);
        badge.setAlignmentX(LEFT_ALIGNMENT);
        welcome.add(badge);
        welcome.add(Box.createVerticalStrut(10));

        JLabel title = new JLabel("<html>Selamat Datang di<br>MSK Production</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Ui.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        welcome.add(title);
        welcome.add(Box.createVerticalStrut(12));

        JLabel description = new JLabel("<html>Aplikasi pengelolaan produksi roti untuk mencatat produk jadi, "
                + "kegiatan produksi, serta hasil produksi secara terstruktur.</html>");
        description.setFont(Ui.FONT.deriveFont(14f));
        description.setForeground(Ui.MUTED);
        description.setAlignmentX(LEFT_ALIGNMENT);
        welcome.add(description);
        welcome.add(Box.createVerticalStrut(26));

        JButton login = Ui.primaryButton("Masuk sebagai Admin");
        login.setFont(Ui.FONT_BOLD.deriveFont(14f));
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        login.setPreferredSize(new Dimension(0, 46));
        login.setAlignmentX(LEFT_ALIGNMENT);
        login.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        login.addActionListener(event -> navigator.onShowLogin());
        welcome.add(login);
        welcome.add(Box.createVerticalStrut(10));

        JButton settings = Ui.secondaryButton("Pengaturan Database");
        settings.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        settings.setAlignmentX(LEFT_ALIGNMENT);
        settings.addActionListener(event -> {
            navigator.onShowDatabaseDialog();
            checkDatabase();
        });
        welcome.add(settings);
        welcome.add(Box.createVerticalStrut(24));

        welcome.add(createStatusPanel());
        welcome.add(Box.createVerticalStrut(18));

        JLabel hint = new JLabel("Akun admin bawaan: admin / admin123");
        hint.setFont(Ui.FONT_SMALL);
        hint.setForeground(Ui.MUTED);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        welcome.add(hint);

        welcome.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("MSK Production v1.0  \u2022  Java Desktop, MySQL, Hibernate, Spring, JasperReports");
        footer.setFont(Ui.FONT_SMALL);
        footer.setForeground(Ui.MUTED);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        welcome.add(footer);
        return welcome;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(248, 250, 252));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createLineBorder(Ui.BORDER));

        statusDot.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusDot.setForeground(Ui.MUTED);
        statusDot.setBorder(new EmptyBorder(0, 14, 0, 0));
        panel.add(statusDot, BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 0));
        text.setOpaque(false);
        statusTitle.setFont(Ui.FONT_BOLD);
        statusTitle.setForeground(Ui.TEXT);
        statusDetail.setFont(Ui.FONT_SMALL);
        statusDetail.setForeground(Ui.MUTED);
        statusHint.setFont(Ui.FONT_SMALL);
        statusHint.setForeground(Ui.DANGER);
        text.add(statusTitle);
        text.add(statusDetail);
        text.add(statusHint);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Memeriksa koneksi database di thread latar agar antarmuka tidak membeku
     * ketika server MySQL lambat merespons.
     */
    public void checkDatabase() {
        statusDot.setForeground(Ui.MUTED);
        statusTitle.setText("Memeriksa koneksi database...");
        statusTitle.setForeground(Ui.TEXT);
        statusDetail.setText(Database.getDescription());
        statusHint.setText(" ");

        new SwingWorker<Boolean, Void>() {
            private String error = "";

            @Override
            protected Boolean doInBackground() {
                try {
                    Database.testConnection(Database.getHost(), Database.getPort(),
                            Database.getUser(), Database.getPassword());
                    return true;
                } catch (Exception ex) {
                    error = ex.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        statusDot.setForeground(Ui.SUCCESS);
                        statusTitle.setText("Database terhubung");
                        statusTitle.setForeground(Ui.SUCCESS);
                        statusHint.setText(" ");
                    } else {
                        statusDot.setForeground(Ui.DANGER);
                        statusTitle.setText("Database belum terhubung");
                        statusTitle.setForeground(Ui.DANGER);
                        statusHint.setText("Periksa MySQL atau buka Pengaturan Database.");
                        if (error != null && !error.isBlank()) {
                            statusDetail.setToolTipText(error);
                        }
                    }
                } catch (Exception ex) {
                    statusTitle.setText("Database belum terhubung");
                    statusTitle.setForeground(Ui.DANGER);
                }
            }
        }.execute();
    }
}
