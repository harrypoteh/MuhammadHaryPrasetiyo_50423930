package com.mycompany.mskproduction.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Kerangka halaman: judul, deskripsi, dan area tombol aksi di kanan atas.
 */
public abstract class BasePage extends JPanel implements Refreshable {

    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    public BasePage(String title, String subtitle) {
        super(new BorderLayout(0, 18));
        setBackground(Ui.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Ui.title(title));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Ui.subtitle(subtitle));
        header.add(titles, BorderLayout.WEST);

        actions.setOpaque(false);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    protected void addAction(Component component) {
        actions.add(component);
    }

    protected JPanel toolbarPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        return panel;
    }
}
