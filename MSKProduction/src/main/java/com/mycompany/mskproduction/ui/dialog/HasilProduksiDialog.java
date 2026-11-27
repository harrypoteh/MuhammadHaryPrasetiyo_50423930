package com.mycompany.mskproduction.ui.dialog;

import com.mycompany.mskproduction.model.Produksi;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Window;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Dialog pencatatan hasil produksi untuk produksi yang masih berjalan.
 */
public class HasilProduksiDialog extends javax.swing.JDialog {

    private final List<Produksi> produksiList;
    private final JComboBox<String> produksiBox = new JComboBox<>();
    private final JLabel rencanaLabel = new JLabel("-");
    private final JTextField hasilField = Ui.textField(18);
    private Integer hasil;
    private Integer produksiId;

    public HasilProduksiDialog(Window owner, List<Produksi> produksiList) {
        super(owner, "Catat Hasil Produksi", ModalityType.APPLICATION_MODAL);
        this.produksiList = produksiList;
        setResizable(false);

        for (Produksi produksi : produksiList) {
            produksiBox.addItem(produksi.getKode() + " - " + produksi.getNamaProduk()
                    + " (" + produksi.getJumlahRencana() + " unit)");
        }
        produksiBox.setFont(Ui.FONT);
        produksiBox.addActionListener(event -> updateRencana());
        rencanaLabel.setFont(Ui.FONT);
        rencanaLabel.setForeground(Ui.TEXT);

        FormPanel form = new FormPanel();
        form.addRow("Produksi", produksiBox);
        form.addRow("Jumlah Rencana", rencanaLabel);
        form.addRow("Jumlah Hasil", hasilField);
        form.addHint("Hasil produksi akan ditambahkan ke stok produk jadi secara otomatis.");

        JButton cancel = Ui.secondaryButton("Batal");
        cancel.addActionListener(event -> dispose());
        JButton save = Ui.primaryButton("Simpan Hasil");
        save.addActionListener(event -> save());
        getRootPane().setDefaultButton(save);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(22, 26, 18, 26));
        body.add(DialogSupport.header("Form Hasil Produksi",
                "Masukkan jumlah produk jadi yang berhasil dihasilkan."), BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        body.add(DialogSupport.footer(cancel, save), BorderLayout.SOUTH);
        setContentPane(body);
        pack();
        setLocationRelativeTo(owner);
        updateRencana();
        SwingUtilities.invokeLater(hasilField::requestFocusInWindow);
    }

    private void updateRencana() {
        int index = produksiBox.getSelectedIndex();
        if (index >= 0 && index < produksiList.size()) {
            Produksi produksi = produksiList.get(index);
            rencanaLabel.setText(produksi.getJumlahRencana() + " unit");
            hasilField.setText(String.valueOf(produksi.getJumlahRencana()));
        }
    }

    private void save() {
        int index = produksiBox.getSelectedIndex();
        if (index < 0) {
            Ui.showError(this, "Tidak ada produksi yang dipilih.");
            return;
        }
        int value;
        try {
            value = Format.integer(hasilField.getText());
        } catch (NumberFormatException ex) {
            Ui.showError(this, "Jumlah hasil harus berupa angka bulat.");
            return;
        }
        if (value < 0) {
            Ui.showError(this, "Jumlah hasil tidak boleh negatif.");
            return;
        }
        this.produksiId = produksiList.get(index).getId();
        this.hasil = value;
        dispose();
    }

    public Integer getProduksiId() {
        return produksiId;
    }

    public Integer getHasil() {
        return hasil;
    }

    /**
     * Memilih salah satu produksi pada combo, dipakai agar dialog langsung
     * menampilkan baris yang sedang disorot pada tabel.
     */
    public void pilihProduksi(int id) {
        for (int index = 0; index < produksiList.size(); index++) {
            if (produksiList.get(index).getId() == id) {
                produksiBox.setSelectedIndex(index);
                updateRencana();
                return;
            }
        }
    }
}
