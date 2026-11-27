package com.mycompany.mskproduction.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Renderer status berwarna (Aman, Menipis, Menunggu, Selesai, dan lainnya).
 */
public class StatusRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
            boolean focused, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
        String status = value == null ? "" : value.toString();
        if (!selected) {
            component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(252, 252, 251));
            component.setForeground(colorOf(status));
        }
        setFont(Ui.FONT.deriveFont(Font.BOLD));
        setBorder(new javax.swing.border.EmptyBorder(0, 10, 0, 10));
        return component;
    }

    private Color colorOf(String status) {
        return switch (status) {
            case "Aman", "Selesai", "SELESAI", "Cukup", "CUKUP" -> Ui.SUCCESS;
            case "Menipis", "Menunggu", "MENUNGGU", "Berjalan", "BERJALAN" -> Ui.WARNING;
            case "Diproses", "DIPROSES" -> new Color(37, 99, 235);
            case "Kurang", "KURANG", "Dibatalkan", "DIBATALKAN" -> Ui.DANGER;
            default -> Ui.TEXT;
        };
    }
}
