package com.mycompany.mskproduction.ui.dialog;

import com.mycompany.mskproduction.dao.ProdukDAO;
import com.mycompany.mskproduction.model.Produk;
import com.mycompany.mskproduction.service.ProductionService;
import com.mycompany.mskproduction.ui.Ui;
import com.mycompany.mskproduction.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Dialog untuk memulai kegiatan produksi baru.
 *
 * <p>Pengguna memilih produk jadi, mengisi jumlah rencana, dan boleh
 * menambahkan catatan. Kode produksi dibuat otomatis oleh
 * {@link ProductionService} dengan pola {@code PRD-001}.</p>
 */
public class ProduksiDialog extends javax.swing.JDialog {

    private final ProdukDAO produkDAO = new ProdukDAO();
    private final ProductionService service = new ProductionService();
    private final JComboBox<String> produkBox = new JComboBox<>();
    private final JTextField jumlahField = Ui.textField(18);
    private final JTextField catatanField = Ui.textField(18);
    private List<Produk> produkList;
    private String kodeProduksi;
    private boolean saved;

    public ProduksiDialog(Window owner) {
        super(owner, "Mulai Produksi", ModalityType.APPLICATION_MODAL);
        setResizable(false);

        muatProduk();
        produkBox.setFont(Ui.FONT);

        FormPanel form = new FormPanel();
        form.addRow("Produk Jadi", produkBox);
        form.addRow("Jumlah Rencana", jumlahField);
        form.addRow("Catatan", catatanField);
        form.addHint("Kode produksi dibuat otomatis, misalnya PRD-004.");

        JButton cancel = Ui.secondaryButton("Batal");
        cancel.addActionListener(event -> dispose());
        JButton save = Ui.primaryButton("Mulai Produksi");
        save.addActionListener(event -> save());
        getRootPane().setDefaultButton(save);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(22, 26, 18, 26));
        body.add(DialogSupport.header("Form Produksi",
                "Tentukan produk dan jumlah yang akan diproduksi."), BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        body.add(DialogSupport.footer(cancel, save), BorderLayout.SOUTH);
        setContentPane(body);
        pack();
        setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(jumlahField::requestFocusInWindow);
    }

    private void muatProduk() {
        try {
            produkList = produkDAO.findAll();
        } catch (SQLException ex) {
            produkList = List.of();
            Ui.showError(this, "Gagal memuat daftar produk.\n" + ex.getMessage());
        }
        for (Produk produk : produkList) {
            produkBox.addItem(produk.getKode() + " - " + produk.getNama());
        }
    }

    private void save() {
        int index = produkBox.getSelectedIndex();
        if (index < 0 || produkList.isEmpty()) {
            Ui.showError(this, "Belum ada produk jadi. Tambahkan produk terlebih dahulu.");
            return;
        }
        int jumlah;
        try {
            jumlah = Format.integer(jumlahField.getText());
        } catch (NumberFormatException ex) {
            Ui.showError(this, "Jumlah rencana harus berupa angka bulat.");
            return;
        }
        if (jumlah <= 0) {
            Ui.showError(this, "Jumlah rencana harus lebih dari nol.");
            return;
        }
        try {
            kodeProduksi = service.mulaiProduksi(produkList.get(index).getId(), jumlah,
                    catatanField.getText());
            saved = true;
            dispose();
        } catch (SQLException ex) {
            Ui.showError(this, "Gagal menyimpan data produksi.\n" + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            Ui.showError(this, ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }

    /** Kode produksi yang baru dibuat, misalnya {@code PRD-004}. */
    public String getKodeProduksi() {
        return kodeProduksi;
    }
}
