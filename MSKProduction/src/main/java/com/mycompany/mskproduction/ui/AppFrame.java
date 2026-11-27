package com.mycompany.mskproduction.ui;

import com.mycompany.mskproduction.model.Session;
import com.mycompany.mskproduction.model.User;
import com.mycompany.mskproduction.ui.dialog.DatabaseDialog;
import com.mycompany.mskproduction.ui.panel.HomePanel;
import com.mycompany.mskproduction.ui.panel.LoginPanel;
import com.mycompany.mskproduction.ui.panel.WorkspacePanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Jendela utama aplikasi.
 *
 * <p>Seluruh alur berjalan di dalam satu jendela memakai {@link CardLayout},
 * sehingga tidak ada jendela baru yang dibuka atau ditutup saat berpindah
 * halaman. Halaman yang tersedia:</p>
 * <ol>
 *   <li>{@link HomePanel} - halaman awal dan status database;</li>
 *   <li>{@link LoginPanel} - form login admin;</li>
 *   <li>{@link WorkspacePanel} - sidebar empat menu berisi dashboard, produk
 *       jadi, produksi, dan halaman laporan JasperReports.</li>
 * </ol>
 *
 * <p>Setelah login berhasil, {@link Session} menyimpan akun aktif sehingga
 * laporan mencantumkan nama pengguna yang sedang memakainya. Tombol "Keluar"
 * pada sidebar membersihkan sesi dan mengembalikan tampilan ke halaman awal.</p>
 */
public class AppFrame extends JFrame implements
        HomePanel.PanelNavigator,
        LoginPanel.PanelNavigator,
        WorkspacePanel.PanelNavigator {

    private static final String CARD_HOME = "HOME";
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_WORKSPACE = "WORKSPACE";
    private static final String TITLE = "MSK Production - Sistem Produksi Roti";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final HomePanel homePanel = new HomePanel(this);
    private final LoginPanel loginPanel = new LoginPanel(this);
    private WorkspacePanel workspacePanel;

    public AppFrame() {
        setTitle(TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 800);
        setMinimumSize(new Dimension(1180, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        contentPanel.add(homePanel, CARD_HOME);
        contentPanel.add(loginPanel, CARD_LOGIN);
        add(contentPanel, BorderLayout.CENTER);

        showHome();
    }

    /** Menampilkan halaman awal beserta pemeriksaan koneksi database. */
    public void showHome() {
        setTitle(TITLE);
        homePanel.checkDatabase();
        cardLayout.show(contentPanel, CARD_HOME);
    }

    /** Menampilkan form login dengan isian yang sudah direset. */
    public void showLogin() {
        setTitle("Login Admin - MSK Production");
        loginPanel.reset();
        cardLayout.show(contentPanel, CARD_LOGIN);
    }

    /**
     * Menampilkan area kerja setelah login.
     *
     * <p>Panel dibuat ulang setiap login agar sidebar menampilkan identitas
     * akun dari sesi terbaru dan seluruh halaman memuat data terkini.</p>
     */
    public void showWorkspace() {
        setTitle(TITLE);

        if (workspacePanel != null) {
            contentPanel.remove(workspacePanel);
        }
        workspacePanel = new WorkspacePanel(this);
        contentPanel.add(workspacePanel, CARD_WORKSPACE);
        contentPanel.revalidate();
        contentPanel.repaint();

        cardLayout.show(contentPanel, CARD_WORKSPACE);
    }

    // ---------------------------------------------------------------
    // HomePanel.PanelNavigator
    // ---------------------------------------------------------------

    @Override
    public void onShowLogin() {
        showLogin();
    }

    @Override
    public void onShowDatabaseDialog() {
        new DatabaseDialog(this).setVisible(true);
    }

    // ---------------------------------------------------------------
    // LoginPanel.PanelNavigator
    // ---------------------------------------------------------------

    @Override
    public void onLoginSuccess(User user) {
        Session.setUser(user);
        showWorkspace();
    }

    @Override
    public void onLoginCancel() {
        showHome();
    }

    // ---------------------------------------------------------------
    // WorkspacePanel.PanelNavigator
    // ---------------------------------------------------------------

    @Override
    public void onLogout() {
        // Area kerja dibuang agar data sesi sebelumnya tidak tertinggal.
        if (workspacePanel != null) {
            contentPanel.remove(workspacePanel);
            workspacePanel = null;
            contentPanel.revalidate();
            contentPanel.repaint();
        }
        showHome();
    }
}
