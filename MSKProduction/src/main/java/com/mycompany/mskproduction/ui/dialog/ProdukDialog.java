package com.mycompany.mskproduction.ui.dialog;

import com.mycompany.mskproduction.dao.ProdukDAO;
import com.mycompany.mskproduction.model.Produk;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class ProdukDialog extends javax.swing.JDialog {

    private final ProdukDAO dao = new ProdukDAO();
    private final Produk existing;
    private final JTextField kodeField = Ui.textField(18);
    private final JTextField namaField = Ui.textField(18);
    private final JTextField hargaField = Ui.textField(18);
    private final JTextField stokField = Ui.textField(18);
    private boolean saved;

    public ProdukDialog(Window owner, Produk existing) {
        super(owner, existing == null ? "Tambah Produk Jadi" : "Ubah Produk Jadi",
                ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        setResizable(false);

        FormPanel form = new FormPanel();
        form.addRow("Kode Produk", kodeField);
        form.addRow("Nama Produk", namaField);
        form.addRow("Harga Jual", hargaField);
        form.addRow("Stok Produk", stokField);
        form.addHint("Stok produk akan bertambah otomatis setelah produksi selesai.");

        if (existing != null) {
            kodeField.setText(existing.getKode());
            namaField.setText(existing.getNama());
            hargaField.setText(Format.decimal(existing.getHargaJual()));
            stokField.setText(Format.decimal(existing.getStok()));
        } else {
            hargaField.setText("0");
            stokField.setText("0");
        }

        JButton cancel = Ui.secondaryButton("Batal");
        cancel.addActionListener(event -> dispose());
        JButton save = Ui.primaryButton("Simpan");
        save.addActionListener(event -> save());
        getRootPane().setDefaultButton(save);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(22, 26, 18, 26));
        body.add(DialogSupport.header("Form Produk Jadi",
                "Masukkan data produk roti yang dihasilkan."), BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        body.add(DialogSupport.footer(cancel, save), BorderLayout.SOUTH);
        setContentPane(body);
        pack();
        setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(kodeField::requestFocusInWindow);
    }

    private void save() {
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        if (kode.isEmpty() || nama.isEmpty()) {
            Ui.showError(this, "Kode dan nama produk wajib diisi.");
            return;
        }
        BigDecimal harga;
        BigDecimal stok;
        try {
            harga = Format.decimal(hargaField.getText());
            stok = Format.decimal(stokField.getText());
        } catch (NumberFormatException ex) {
            Ui.showError(this, "Harga dan stok harus berupa angka yang valid.");
            return;
        }
        if (harga.signum() < 0 || stok.signum() < 0) {
            Ui.showError(this, "Harga dan stok tidak boleh negatif.");
            return;
        }

        Produk item = new Produk();
        if (existing != null) {
            item.setId(existing.getId());
        }
        item.setKode(kode);
        item.setNama(nama);
        item.setHargaJual(harga);
        item.setStok(stok);
        try {
            if (existing == null) {
                dao.insert(item);
            } else {
                dao.update(item);
            }
            saved = true;
            dispose();
        } catch (SQLException ex) {
            String message = ex.getMessage() != null && ex.getMessage().contains("Duplicate")
                    ? "Kode produk \"" + kode + "\" sudah digunakan. Gunakan kode lain."
                    : "Data gagal disimpan.\n" + ex.getMessage();
            Ui.showError(this, message);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
