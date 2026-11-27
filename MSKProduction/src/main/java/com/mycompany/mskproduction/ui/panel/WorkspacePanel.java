package com.mycompany.mskproduction.ui.panel;

import com.mycompany.mskproduction.model.Session;
import com.mycompany.mskproduction.model.User;
import com.mycompany.mskproduction.ui.Refreshable;
import com.mycompany.mskproduction.ui.Ui;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Area kerja setelah login berhasil.
 *
 * <p>Panel ini menggabungkan sidebar navigasi dengan area konten yang memakai
 * {@link CardLayout}, sehingga perpindahan menu tidak membuka jendela baru.
 * Menu yang tersedia adalah modul produk jadi, modul produksi, dan halaman
 * laporan JasperReports.</p>
 *
 * <p>Tombol "Keluar" tidak menutup aplikasi, melainkan meminta jendela induk
 * kembali ke halaman awal melalui {@link PanelNavigator#onLogout()}.</p>
 */
public class WorkspacePanel extends JPanel {

    /** Navigasi yang disediakan area kerja untuk jendela induk. */
    public interface PanelNavigator {
        void onLogout();
    }

    private final PanelNavigator navigator;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private final JLabel breadcrumb = new JLabel("Dashboard");

    public WorkspacePanel(PanelNavigator navigator) {
        this.navigator = navigator;
        setLayout(new BorderLayout());
        setBackground(Ui.BACKGROUND);

        cards.setBackground(Ui.BACKGROUND);
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(Ui.BACKGROUND);
        mainArea.add(createTopBar(), BorderLayout.NORTH);
        mainArea.add(cards, BorderLayout.CENTER);

        add(createSidebar(), BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);

        registerPage("Dashboard", new DashboardPanel());
        registerPage("Produk Jadi", new ProdukPanel());
        registerPage("Produksi", new ProduksiPanel());
        registerPage("Laporan JasperReports", new ReportPanel());

        showPage("Dashboard");
    }

    private void registerPage(String key, JComponent page) {
        pages.put(key, page);
        cards.add(page, key);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Ui.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(236, 0));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(26, 24, 22, 20));

        JLabel logo = new JLabel("MSK");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel production = new JLabel("PRODUCTION");
        production.setFont(new Font("Segoe UI", Font.BOLD, 11));
        production.setForeground(new Color(251, 191, 36));
        production.setAlignmentX(LEFT_ALIGNMENT);
        JLabel tagline = new JLabel("Bakery Production System");
        tagline.setFont(Ui.FONT_SMALL);
        tagline.setForeground(new Color(168, 162, 158));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        brand.add(logo);
        brand.add(production);
        brand.add(Box.createVerticalStrut(6));
        brand.add(tagline);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(4, 12, 12, 12));

        JLabel menuLabel = new JLabel("MENU UTAMA");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuLabel.setForeground(new Color(120, 113, 108));
        menuLabel.setBorder(new EmptyBorder(0, 10, 8, 0));
        menuLabel.setAlignmentX(LEFT_ALIGNMENT);
        nav.add(menuLabel);

        String[] menus = {"Dashboard", "Produk Jadi", "Produksi", "Laporan JasperReports"};
        for (String menu : menus) {
            JButton button = navButton(menu);
            navButtons.put(menu, button);
            nav.add(button);
            nav.add(Box.createVerticalStrut(3));
        }
        nav.add(Box.createVerticalGlue());
        sidebar.add(nav, BorderLayout.CENTER);
        sidebar.add(createUserPanel(), BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton navButton(String key) {
        JButton button = new JButton(key);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setFont(Ui.FONT);
        button.setForeground(new Color(214, 211, 209));
        button.setBackground(Ui.SIDEBAR);
        button.setBorder(new EmptyBorder(10, 16, 10, 12));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.addActionListener(event -> showPage(key));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (!button.getForeground().equals(new Color(251, 191, 36))) {
                    button.setBackground(Ui.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (!button.getForeground().equals(new Color(251, 191, 36))) {
                    button.setBackground(Ui.SIDEBAR);
                }
            }
        });
        return button;
    }

    private JPanel createUserPanel() {
        User user = Session.getUser();
        String nama = user == null ? "Administrator" : user.getNama();
        String role = user == null ? "ADMIN" : user.getRole();
        String inisial = user == null ? "A" : user.getInisial();

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(33, 30, 29));
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(68, 64, 60)),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel avatar = new JLabel(inisial, JLabel.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(Ui.PRIMARY);
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        avatar.setPreferredSize(new Dimension(36, 36));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel nameLabel = new JLabel(nama);
        nameLabel.setFont(Ui.FONT_BOLD);
        nameLabel.setForeground(Color.WHITE);
        JLabel roleLabel = new JLabel(role);
        roleLabel.setFont(Ui.FONT_SMALL);
        roleLabel.setForeground(new Color(168, 162, 158));
        identity.add(nameLabel);
        identity.add(roleLabel);

        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.add(avatar, BorderLayout.WEST);
        left.add(identity, BorderLayout.CENTER);

        JButton logout = new JButton("Keluar");
        logout.setFont(Ui.FONT_SMALL);
        logout.setForeground(new Color(214, 211, 209));
        logout.setContentAreaFilled(false);
        logout.setBorder(new EmptyBorder(6, 8, 6, 4));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(event -> logout());

        wrapper.add(left, BorderLayout.CENTER);
        wrapper.add(logout, BorderLayout.EAST);
        return wrapper;
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER),
                new EmptyBorder(15, 26, 15, 26)));

        JPanel breadcrumbPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        breadcrumbPanel.setOpaque(false);
        JLabel app = new JLabel("MSK Production");
        app.setFont(Ui.FONT_SMALL);
        app.setForeground(Ui.MUTED);
        JLabel separator = new JLabel("  /  ");
        separator.setFont(Ui.FONT_SMALL);
        separator.setForeground(Ui.BORDER);
        breadcrumb.setFont(Ui.FONT_BOLD);
        breadcrumb.setForeground(Ui.TEXT);
        breadcrumbPanel.add(app);
        breadcrumbPanel.add(separator);
        breadcrumbPanel.add(breadcrumb);
        bar.add(breadcrumbPanel, BorderLayout.WEST);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        JLabel date = new JLabel(LocalDate.now().format(formatter));
        date.setFont(Ui.FONT_SMALL);
        date.setForeground(Ui.MUTED);
        bar.add(date, BorderLayout.EAST);
        return bar;
    }

    private void showPage(String key) {
        JComponent page = pages.get(key);
        if (page == null) {
            return;
        }
        cardLayout.show(cards, key);
        breadcrumb.setText(key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton button = entry.getValue();
            button.setBackground(active ? Ui.SIDEBAR_HOVER : Ui.SIDEBAR);
            button.setForeground(active ? new Color(251, 191, 36) : new Color(214, 211, 209));
            button.setFont(active ? Ui.FONT_BOLD : Ui.FONT);
        }
        if (page instanceof Refreshable refreshable) {
            refreshable.refreshData();
        }
    }

    private void logout() {
        if (!Ui.confirm(this, "Keluar dari akun ini?")) {
            return;
        }
        Session.clear();
        navigator.onLogout();
    }
}
