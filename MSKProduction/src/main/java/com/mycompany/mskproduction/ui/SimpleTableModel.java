package com.mycompany.mskproduction.ui;

import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 * Model tabel sederhana yang tidak dapat diedit langsung oleh pengguna.
 */
public class SimpleTableModel extends DefaultTableModel {

    public SimpleTableModel(String... columns) {
        super(columns, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    public void setRows(List<Object[]> rows) {
        setRowCount(0);
        for (Object[] row : rows) {
            addRow(row);
        }
    }
}
