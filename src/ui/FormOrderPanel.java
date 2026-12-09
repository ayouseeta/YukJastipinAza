package ui;

import data.OrderManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.JastipOrder;
import utils.ValidationException;

public class FormOrderPanel extends JPanel {
    private final OrderManager manager;
    private final Runnable onDataChanged;
    private boolean isLoadingForm = false;
    private int currentQty = 1;

    private JTextField txtKode;
    private JComboBox<String> cmbStatusOrder;
    private JTextField txtPembeli;
    private JTextField txtNoWa;
    private JTextField txtBarang;
    private JTextField txtQtyDisplay;
    private JTextField txtHargaSatuan;
    private JTextField txtFee;
    private JTextField txtDpAwal;
    private JTextField txtResiLokal;

    private JLabel lblPrevSubtotal;
    private JLabel lblPrevFee;
    private JLabel lblPrevTotal;
    private JLabel lblPrevDp;
    private JLabel lblPrevSisa;
    private JLabel lblPrevStatusBayar;

    public FormOrderPanel(OrderManager manager, Runnable onDataChanged) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;
        initUI();
        hitungKalkulatorForm(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(16, 16));
        setBackground(PastelTheme.BG_BASE);
        setBorder(BorderFactory.createEmptyBorder(14, 4, 4, 4));

        // input data
        JPanel formCard = new JPanel(new BorderLayout(10, 12));
        formCard.setBackground(PastelTheme.CARD_SURFACE);
        formCard.setBorder(PastelTheme.createCardBorder());

        JLabel lblSection = new JLabel("Detail Pesanan & Biaya Jastip");
        lblSection.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblSection.setForeground(PastelTheme.TEXT_PLUM);
        formCard.add(lblSection, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(PastelTheme.CARD_SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtKode = PastelTheme.createTextField("(Otomatis)");
        txtKode.setEditable(false);
        txtKode.setBackground(PastelTheme.LILAC_TINT);
        txtKode.setFont(new Font("SansSerif", Font.BOLD, 12));

        cmbStatusOrder = new JComboBox<>(new String[]{"Dibeli di LN", "Siap Dikirim", "Dikirim", "Sampai"});
        PastelTheme.styleComboBox(cmbStatusOrder);
        cmbStatusOrder.addActionListener(e -> {
            if (!isLoadingForm) perbaruiResiOtomatisSaatStatusBerubah();
        });

        txtPembeli = PastelTheme.createTextField("");
        txtNoWa = PastelTheme.createTextField("");
        txtBarang = PastelTheme.createTextField("");
        txtHargaSatuan = PastelTheme.createTextField("");
        txtFee = PastelTheme.createTextField("0");
        txtDpAwal = PastelTheme.createTextField("0");

        txtResiLokal = PastelTheme.createTextField("-");
        txtResiLokal.setBackground(PastelTheme.LILAC_TINT);
        txtResiLokal.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel qtyPanel = buatStepperJumlah();

        // kode order dan status order
        tambahFieldGrid(grid, gbc, 0, 0, "Kode Order", txtKode);
        tambahFieldGrid(grid, gbc, 2, 0, "Status Order", cmbStatusOrder);

        // namaa pembeli dan no wa 
        tambahFieldGrid(grid, gbc, 0, 1, "Nama Pembeli", txtPembeli);
        tambahFieldGrid(grid, gbc, 2, 1, "No. WhatsApp", txtNoWa);

        // nama barang dan jumlah
        tambahFieldGrid(grid, gbc, 0, 2, "Nama Barang", txtBarang);
        tambahFieldGrid(grid, gbc, 2, 2, "Jumlah (Qty)", qtyPanel);

        // harga satuan dan fee 15%
        tambahFieldGrid(grid, gbc, 0, 3, "Harga Satuan (Rp)", txtHargaSatuan);
        tambahFieldGrid(grid, gbc, 2, 3, "Fee Jastip 15% (Rp)", txtFee);

        // dp awal dan no resi
        JPanel dpPanel = new JPanel(new BorderLayout(6, 0));
        dpPanel.setBackground(PastelTheme.CARD_SURFACE);
        dpPanel.add(txtDpAwal, BorderLayout.CENTER);

        JPanel dpBtnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        dpBtnBox.setBackground(PastelTheme.CARD_SURFACE);
        PastelTheme.RoundedButton btnDp50 = new PastelTheme.RoundedButton("DP 50%", PastelTheme.BUTTER_BG, PastelTheme.BUTTER_FG);
        PastelTheme.RoundedButton btnLunas100 = new PastelTheme.RoundedButton("100%", PastelTheme.MINT_BG, PastelTheme.MINT_FG);
        btnDp50.setMargin(new Insets(4, 8, 4, 8));
        btnLunas100.setMargin(new Insets(4, 8, 4, 8));
        btnDp50.addActionListener(e -> isiDpPersen(0.5));
        btnLunas100.addActionListener(e -> isiDpPersen(1.0));
        dpBtnBox.add(btnDp50);
        dpBtnBox.add(btnLunas100);
        dpPanel.add(dpBtnBox, BorderLayout.EAST);

        tambahFieldGrid(grid, gbc, 0, 4, "DP Awal (Rp)", dpPanel);
        tambahFieldGrid(grid, gbc, 2, 4, "No. Resi Lokal", txtResiLokal);

        pasangListenerKalkulasi();
        formCard.add(grid, BorderLayout.CENTER);

        // baris tombol CRUD
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        btnRow.setBackground(PastelTheme.CARD_SURFACE);

        PastelTheme.RoundedButton btnTambah = new PastelTheme.RoundedButton("+ Simpan Pesanan Baru", PastelTheme.ACCENT_LAVENDER, Color.WHITE);
        PastelTheme.RoundedButton btnUpdate = new PastelTheme.RoundedButton("Simpan Perubahan (Update)", PastelTheme.LILAC_TINT, PastelTheme.TEXT_PLUM);
        PastelTheme.RoundedButton btnReset = new PastelTheme.RoundedButton("Reset Form", PastelTheme.ROSE_BG, PastelTheme.ROSE_FG);

        btnTambah.addActionListener(e -> aksiTambahOrder());
        btnUpdate.addActionListener(e -> aksiUpdateOrder());
        btnReset.addActionListener(e -> resetForm());

        btnRow.add(btnTambah);
        btnRow.add(btnUpdate);
        btnRow.add(btnReset);
        formCard.add(btnRow, BorderLayout.SOUTH);

        // rincian tagihan
        JPanel calcCard = new JPanel(new BorderLayout(10, 12));
        calcCard.setBackground(PastelTheme.CARD_SURFACE);
        calcCard.setBorder(PastelTheme.createCardBorder());
        calcCard.setPreferredSize(new Dimension(310, 0));

        JLabel lblCalcTitle = new JLabel("Rincian Tagihan Pembeli");
        lblCalcTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblCalcTitle.setForeground(PastelTheme.TEXT_PLUM);
        calcCard.add(lblCalcTitle, BorderLayout.NORTH);

        JPanel calcRows = new JPanel(new GridLayout(6, 2, 6, 14));
        calcRows.setBackground(PastelTheme.CARD_SURFACE);

        lblPrevSubtotal = PastelTheme.createValueLabel("Rp0", false);
        lblPrevFee = PastelTheme.createValueLabel("Rp0", false);
        lblPrevTotal = PastelTheme.createValueLabel("Rp0", true);
        lblPrevTotal.setForeground(PastelTheme.ACCENT_DARK);
        lblPrevTotal.setFont(new Font("SansSerif", Font.BOLD, 15));

        lblPrevDp = PastelTheme.createValueLabel("Rp0", false);
        lblPrevSisa = PastelTheme.createValueLabel("Rp0", true);
        lblPrevStatusBayar = new JLabel("Belum Bayar", SwingConstants.CENTER);
        lblPrevStatusBayar.setOpaque(true);
        lblPrevStatusBayar.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPrevStatusBayar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        calcRows.add(PastelTheme.createLabelMuted("Subtotal Barang:"));
        calcRows.add(lblPrevSubtotal);
        calcRows.add(PastelTheme.createLabelMuted("Fee Jastip (15%):"));
        calcRows.add(lblPrevFee);
        calcRows.add(PastelTheme.createLabelBold("Total Tagihan:"));
        calcRows.add(lblPrevTotal);
        calcRows.add(PastelTheme.createLabelMuted("DP Dibayar:"));
        calcRows.add(lblPrevDp);
        calcRows.add(PastelTheme.createLabelBold("Sisa Tagihan:"));
        calcRows.add(lblPrevSisa);
        calcRows.add(PastelTheme.createLabelMuted("Status Bayar:"));
        calcRows.add(lblPrevStatusBayar);

        JPanel calcWrapper = new JPanel(new BorderLayout());
        calcWrapper.setBackground(PastelTheme.CARD_SURFACE);
        calcWrapper.add(calcRows, BorderLayout.NORTH);
        calcCard.add(calcWrapper, BorderLayout.CENTER);

        add(formCard, BorderLayout.CENTER);
        add(calcCard, BorderLayout.EAST);
    }

    private JPanel buatStepperJumlah() {
        JPanel qtyPanel = new JPanel(new BorderLayout(6, 0));
        qtyPanel.setBackground(PastelTheme.CARD_SURFACE);

        PastelTheme.RoundedButton btnMinus = new PastelTheme.RoundedButton("-", PastelTheme.LILAC_TINT, PastelTheme.TEXT_PLUM);
        PastelTheme.RoundedButton btnPlus = new PastelTheme.RoundedButton("+", PastelTheme.ACCENT_LAVENDER, Color.WHITE);
        btnMinus.setPreferredSize(new Dimension(42, 32));
        btnPlus.setPreferredSize(new Dimension(42, 32));
        btnMinus.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnPlus.setFont(new Font("SansSerif", Font.BOLD, 15));

        txtQtyDisplay = PastelTheme.createTextField("1");
        txtQtyDisplay.setEditable(false);
        txtQtyDisplay.setFocusable(false);
        txtQtyDisplay.setHorizontalAlignment(SwingConstants.CENTER);
        txtQtyDisplay.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnMinus.addActionListener(e -> ubahJumlah(-1));
        btnPlus.addActionListener(e -> ubahJumlah(1));

        qtyPanel.add(btnMinus, BorderLayout.WEST);
        qtyPanel.add(txtQtyDisplay, BorderLayout.CENTER);
        qtyPanel.add(btnPlus, BorderLayout.EAST);
        return qtyPanel;
    }

    private void ubahJumlah(int delta) {
        int baru = currentQty + delta;
        if (baru < 1) baru = 1;
        currentQty = baru;
        txtQtyDisplay.setText(String.valueOf(currentQty));
        hitungKalkulatorForm(true);
    }

    private void perbaruiResiOtomatisSaatStatusBerubah() {
        String status = (String) cmbStatusOrder.getSelectedItem();
        String resiSaatIni = txtResiLokal.getText().trim();

        if (OrderManager.butuhResiOtomatis(status)) {
            if (resiSaatIni.isEmpty() || resiSaatIni.equals("-")) {
                txtResiLokal.setText(manager.generateResiOtomatis());
            }
        } else {
            txtResiLokal.setText("-");
        }
    }

    private void tambahFieldGrid(JPanel panel, GridBagConstraints gbc, int col, int row, String label, JComponent field) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(PastelTheme.TEXT_PLUM);
        panel.add(lbl, gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void pasangListenerKalkulasi() {
        DocumentListener autoFeeListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!isLoadingForm) hitungKalkulatorForm(true); }
            @Override public void removeUpdate(DocumentEvent e) { if (!isLoadingForm) hitungKalkulatorForm(true); }
            @Override public void changedUpdate(DocumentEvent e) { if (!isLoadingForm) hitungKalkulatorForm(true); }
        };

        DocumentListener manualListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!isLoadingForm) hitungKalkulatorForm(false); }
            @Override public void removeUpdate(DocumentEvent e) { if (!isLoadingForm) hitungKalkulatorForm(false); }
            @Override public void changedUpdate(DocumentEvent e) { if (!isLoadingForm) hitungKalkulatorForm(false); }
        };

        txtHargaSatuan.getDocument().addDocumentListener(autoFeeListener);
        txtFee.getDocument().addDocumentListener(manualListener);
        txtDpAwal.getDocument().addDocumentListener(manualListener);
    }

    private void hitungKalkulatorForm(boolean hitungUlangFee15Persen) {
        long harga = parseAngkaAman(txtHargaSatuan.getText());
        long subtotal = harga * currentQty;

        if (hitungUlangFee15Persen) {
            long feeOtomatis = Math.round(subtotal * 0.15);
            isLoadingForm = true;
            txtFee.setText(String.valueOf(feeOtomatis));
            isLoadingForm = false;
        }

        long fee = parseAngkaAman(txtFee.getText());
        long total = subtotal + fee;
        long dp = parseAngkaAman(txtDpAwal.getText());
        long sisa = Math.max(0, total - dp);

        lblPrevSubtotal.setText(PastelTheme.formatRupiah(subtotal));
        lblPrevFee.setText(PastelTheme.formatRupiah(fee));
        lblPrevTotal.setText(PastelTheme.formatRupiah(total));
        lblPrevDp.setText(PastelTheme.formatRupiah(dp));
        lblPrevSisa.setText(PastelTheme.formatRupiah(sisa));

        if (total == 0 || dp == 0) {
            lblPrevStatusBayar.setText("Belum Bayar");
            lblPrevStatusBayar.setBackground(PastelTheme.ROSE_BG);
            lblPrevStatusBayar.setForeground(PastelTheme.ROSE_FG);
        } else if (dp < total) {
            lblPrevStatusBayar.setText("DP (" + Math.round((dp * 100.0) / total) + "%)");
            lblPrevStatusBayar.setBackground(PastelTheme.BUTTER_BG);
            lblPrevStatusBayar.setForeground(PastelTheme.BUTTER_FG);
        } else {
            lblPrevStatusBayar.setText("LUNAS");
            lblPrevStatusBayar.setBackground(PastelTheme.MINT_BG);
            lblPrevStatusBayar.setForeground(PastelTheme.MINT_FG);
        }
    }

    private void isiDpPersen(double rasio) {
        long harga = parseAngkaAman(txtHargaSatuan.getText());
        long fee = parseAngkaAman(txtFee.getText());
        long total = (harga * currentQty) + fee;
        txtDpAwal.setText(String.valueOf(Math.round(total * rasio)));
    }

    private long parseAngkaAman(String teks) {
        try {
            String bersih = teks.trim().replace(".", "").replace(",", "");
            return bersih.isEmpty() ? 0 : Long.parseLong(bersih);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void aksiTambahOrder() {
        try {
            long harga = Long.parseLong(txtHargaSatuan.getText().trim());
            long fee = Long.parseLong(txtFee.getText().trim());
            long dp = Long.parseLong(txtDpAwal.getText().trim());

            JastipOrder baru = manager.tambahOrder(
                    txtPembeli.getText(), txtNoWa.getText(), txtBarang.getText(),
                    harga, currentQty, fee, dp,
                    (String) cmbStatusOrder.getSelectedItem(), txtResiLokal.getText()
            );

            onDataChanged.run();
            resetForm();
            JOptionPane.showMessageDialog(this,
                    "Pesanan berhasil disimpan dengan kode: " + baru.getKodeOrder(),
                    "Pesanan Tercatat", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Harga Satuan, Fee Jastip, dan DP Awal harus berupa angka bulat!",
                    "Error Input Angka", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUpdateOrder() {
        String kode = txtKode.getText();
        if (kode.equals("(Otomatis)") || kode.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih pesanan dari tab Rekap Pemesanan terlebih dahulu untuk diubah.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            long harga = Long.parseLong(txtHargaSatuan.getText().trim());
            long fee = Long.parseLong(txtFee.getText().trim());
            long dp = Long.parseLong(txtDpAwal.getText().trim());

            manager.updateOrder(
                    kode, txtPembeli.getText(), txtNoWa.getText(), txtBarang.getText(),
                    harga, currentQty, fee, dp,
                    (String) cmbStatusOrder.getSelectedItem(), txtResiLokal.getText()
            );

            onDataChanged.run();
            resetForm();
            JOptionPane.showMessageDialog(this,
                    "Perubahan pada pesanan " + kode + " berhasil disimpan.",
                    "Update Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pastikan kolom Harga, Fee, dan DP diisi dengan angka bulat!",
                    "Error Input Angka", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void muatOrderUntukEdit(JastipOrder o) {
        isLoadingForm = true;
        txtKode.setText(o.getKodeOrder());
        cmbStatusOrder.setSelectedItem(o.getStatusOrder());
        txtPembeli.setText(o.getNamaPembeli());
        txtNoWa.setText(o.getNoWa());
        txtBarang.setText(o.getNamaBarang());
        currentQty = Math.max(1, o.getQty());
        txtQtyDisplay.setText(String.valueOf(currentQty));
        txtHargaSatuan.setText(String.valueOf(o.getHargaSatuan()));
        txtFee.setText(String.valueOf(o.getFeeJastip()));
        txtDpAwal.setText(String.valueOf(o.getDpAwal()));
        txtResiLokal.setText(o.getResiLokal());
        isLoadingForm = false;

        hitungKalkulatorForm(false);
    }

    public String getKodeSedangDiedit() {
        return txtKode.getText();
    }

    public void resetForm() {
        isLoadingForm = true;
        txtKode.setText("(Otomatis)");
        cmbStatusOrder.setSelectedIndex(0);
        txtPembeli.setText("");
        txtNoWa.setText("");
        txtBarang.setText("");
        currentQty = 1;
        txtQtyDisplay.setText("1");
        txtHargaSatuan.setText("");
        txtFee.setText("0");
        txtDpAwal.setText("0");
        txtResiLokal.setText("-");
        isLoadingForm = false;

        hitungKalkulatorForm(true);
    }
}
