package com.mycompany.mskproduction.ui.panel;

import com.mycompany.mskproduction.dao.ProdukDAO;
import com.mycompany.mskproduction.model.Produk;
import com.mycompany.mskproduction.ui.BasePage;
import com.mycompany.mskproduction.ui.SimpleTableModel;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.ui.dialog.ProdukDialog;
import com.mycompany.mskproduction.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class ProdukPanel extends BasePage {

    private final ProdukDAO dao = new ProdukDAO();
    private final SimpleTableModel model = new SimpleTableModel("No", "Kode", "Nama Produk", "Harga Jual", "Stok");
    private final JTable table = Ui.table();
    private final JTextField searchField = Ui.textField(18);
    private final JButton editButton = Ui.secondaryButton("Ubah");
    private final JButton deleteButton = Ui.dangerButton("Hapus");
    private final List<Produk> data = new ArrayList<>();

    public ProdukPanel() {
        super("Data Produk Jadi", "Kelola produk roti yang dihasilkan beserta stok yang tersedia.");
        JButton addButton = Ui.primaryButton("+ Tambah Produk");
        addButton.addActionListener(event -> openDialog(null));
        addAction(addButton);

        searchField.putClientProperty("JTextField.placeholderText", "Cari kode atau nama produk...");
        JPanel left = new JPanel(new BorderLayout(8, 0));
        left.setOpaque(false);
        left.add(Ui.muted("Cari"), BorderLayout.WEST);
        left.add(searchField, BorderLayout.CENTER);

        JButton refresh = Ui.secondaryButton("Segarkan");
        refresh.addActionListener(event -> loadData());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(refresh);
        right.add(editButton);
        right.add(deleteButton);

        JPanel toolbar = toolbarPanel();
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        table.setModel(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(toolbar, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        editButton.addActionListener(event -> editSelected());
        deleteButton.addActionListener(event -> deleteSelected());
        table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    editSelected();
                }
            }
        });
        Ui.onTextChange(searchField, this::loadData);
        loadData();
    }

    @Override
    public void refreshData() {
        loadData();
    }

    private void loadData() {
        try {
            List<Produk> items = dao.findAll(searchField.getText());
            data.clear();
            data.addAll(items);
            List<Object[]> rows = new ArrayList<>();
            int number = 1;
            for (Produk item : items) {
                rows.add(new Object[]{
                    number++,
                    item.getKode(),
                    item.getNama(),
                    Format.money(item.getHargaJual()),
                    Format.decimal(item.getStok())
                });
            }
            model.setRows(rows);
            updateButtons();
        } catch (SQLException ex) {
            Ui.showError(this, "Gagal memuat data produk.\n" + ex.getMessage());
        }
    }

    private void updateButtons() {
        boolean selected = table.getSelectedRow() >= 0;
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private void openDialog(Produk item) {
        ProdukDialog dialog = new ProdukDialog(SwingUtilities.getWindowAncestor(this), item);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            return;
        }
        openDialog(data.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= data.size()) {
            return;
        }
        Produk item = data.get(row);
        if (!Ui.confirm(this, "Hapus produk \"" + item.getNama() + "\"?\n"
                + "Produk yang sudah dipakai pada data produksi tidak dapat dihapus.")) {
            return;
        }
        try {
            dao.delete(item.getId());
            loadData();
        } catch (SQLException ex) {
            String message = ex.getMessage() != null && ex.getMessage().toLowerCase().contains("foreign key")
                    ? "Produk tidak dapat dihapus karena masih dipakai pada data produksi."
                    : "Gagal menghapus produk.\n" + ex.getMessage();
            Ui.showError(this, message);
        }
    }
}
