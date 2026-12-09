package ui;

import data.OrderManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.JastipOrder;

public class PengirimanPanel extends JPanel {
    private final OrderManager manager;
    private final Runnable onDataChanged;

    private JCheckBox chkHanyaTindakLanjut;
    private JTable tabelPengiriman;
    private DefaultTableModel modelPengiriman;
    private JLabel lblDetailInfo;
    private JLabel lblKondisiWa;
    private JTextArea txtPesanWa;

    public PengirimanPanel(OrderManager manager, Runnable onDataChanged) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(PastelTheme.BG_BASE);
        setBorder(BorderFactory.createEmptyBorder(14, 4, 4, 4));

        JPanel topCard = new JPanel(new BorderLayout(8, 8));
        topCard.setBackground(PastelTheme.CARD_SURFACE);
        topCard.setBorder(PastelTheme.createCardBorder());

        JPanel filterBar = new JPanel(new BorderLayout());
        filterBar.setBackground(PastelTheme.CARD_SURFACE);

        JLabel lblJudul = new JLabel("Antrean Follow-Up Pembayaran & Pengiriman");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblJudul.setForeground(PastelTheme.TEXT_PLUM);

        chkHanyaTindakLanjut = new JCheckBox("Tampilkan hanya yang belum lunas / belum sampai");
        chkHanyaTindakLanjut.setBackground(PastelTheme.CARD_SURFACE);
        chkHanyaTindakLanjut.setForeground(PastelTheme.TEXT_MUTED);
        chkHanyaTindakLanjut.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chkHanyaTindakLanjut.addActionListener(e -> refreshData());

        filterBar.add(lblJudul, BorderLayout.WEST);
        filterBar.add(chkHanyaTindakLanjut, BorderLayout.EAST);

        String[] kolom = {"Kode", "Pembeli", "No. WA", "Barang", "Total", "DP", "Sisa Bayar", "Bayar", "Status Order", "Resi"};
        modelPengiriman = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tabelPengiriman = new JTable(modelPengiriman);
        PastelTheme.styleTable(tabelPengiriman);
        tabelPengiriman.getColumnModel().getColumn(7).setCellRenderer(new PastelTheme.PastelStatusRenderer());
        tabelPengiriman.getColumnModel().getColumn(8).setCellRenderer(new PastelTheme.PastelStatusRenderer());

        tabelPengiriman.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) perbaruiPanelWhatsApp();
        });

        topCard.add(filterBar, BorderLayout.NORTH);
        topCard.add(PastelTheme.createStyledScrollPane(tabelPengiriman), BorderLayout.CENTER);

        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomGrid.setBackground(PastelTheme.BG_BASE);
        bottomGrid.setPreferredSize(new Dimension(0, 235));

        JPanel actionCard = new JPanel(new BorderLayout(8, 10));
        actionCard.setBackground(PastelTheme.CARD_SURFACE);
        actionCard.setBorder(PastelTheme.createCardBorder());

        JLabel lblAksiTitle = new JLabel("Aksi Cepat Pesanan Terpilih");
        lblAksiTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblAksiTitle.setForeground(PastelTheme.TEXT_PLUM);

        lblDetailInfo = new JLabel("<html><span style='color:#655B80;'>Pilih salah satu baris pesanan di tabel atas untuk memproses pelunasan, resi otomatis, atau menghubungi pembeli.</span></html>");
        lblDetailInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDetailInfo.setVerticalAlignment(SwingConstants.TOP);

        JPanel btnGroup = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGroup.setBackground(PastelTheme.CARD_SURFACE);

        PastelTheme.RoundedButton btnLunasi = new PastelTheme.RoundedButton("Lunasi Pembayaran", PastelTheme.MINT_BG, PastelTheme.MINT_FG);
        PastelTheme.RoundedButton btnSiapKirim = new PastelTheme.RoundedButton("Siap Dikirim (+Resi)", PastelTheme.PERIWINKLE_BG, PastelTheme.PERIWINKLE_FG);
        PastelTheme.RoundedButton btnKirim = new PastelTheme.RoundedButton("Tandai Dikirim", PastelTheme.SKY_BG, PastelTheme.SKY_FG);
        PastelTheme.RoundedButton btnSampai = new PastelTheme.RoundedButton("Tandai Sampai", PastelTheme.LILAC_TINT, PastelTheme.TEXT_PLUM);

        btnLunasi.addActionListener(e -> aksiLunasiPesanan());
        btnSiapKirim.addActionListener(e -> aksiTandaiSiapDikirim());
        btnKirim.addActionListener(e -> aksiTandaiDikirim());
        btnSampai.addActionListener(e -> aksiTandaiSampai());

        btnGroup.add(btnLunasi);
        btnGroup.add(btnSiapKirim);
        btnGroup.add(btnKirim);
        btnGroup.add(btnSampai);

        actionCard.add(lblAksiTitle, BorderLayout.NORTH);
        actionCard.add(lblDetailInfo, BorderLayout.CENTER);
        actionCard.add(btnGroup, BorderLayout.SOUTH);

        JPanel waCard = new JPanel(new BorderLayout(8, 8));
        waCard.setBackground(PastelTheme.CARD_SURFACE);
        waCard.setBorder(PastelTheme.createCardBorder());

        JPanel waHeader = new JPanel(new BorderLayout());
        waHeader.setBackground(PastelTheme.CARD_SURFACE);

        JLabel lblWaTitle = new JLabel("Pesan Otomatis WhatsApp");
        lblWaTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblWaTitle.setForeground(PastelTheme.TEXT_PLUM);

        lblKondisiWa = new JLabel("Belum Dipilih", SwingConstants.CENTER);
        lblKondisiWa.setOpaque(true);
        lblKondisiWa.setBackground(PastelTheme.LILAC_TINT);
        lblKondisiWa.setForeground(PastelTheme.TEXT_PLUM);
        lblKondisiWa.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblKondisiWa.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        waHeader.add(lblWaTitle, BorderLayout.WEST);
        waHeader.add(lblKondisiWa, BorderLayout.EAST);

        txtPesanWa = new JTextArea("Pilih pesanan di tabel atas untuk melihat draft pesan WhatsApp otomatis...");
        txtPesanWa.setLineWrap(true);
        txtPesanWa.setWrapStyleWord(true);
        txtPesanWa.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtPesanWa.setForeground(PastelTheme.TEXT_PLUM);
        txtPesanWa.setBackground(PastelTheme.INPUT_SURFACE);
        txtPesanWa.setCaretColor(PastelTheme.ACCENT_DARK);
        txtPesanWa.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        PastelTheme.RoundedButton btnKirimWa = new PastelTheme.RoundedButton("Buka WhatsApp & Kirim Pesan (wa.me)", PastelTheme.ACCENT_LAVENDER, Color.WHITE);
        btnKirimWa.addActionListener(e -> aksiBukaWhatsApp());

        waCard.add(waHeader, BorderLayout.NORTH);
        waCard.add(PastelTheme.createStyledScrollPane(txtPesanWa), BorderLayout.CENTER);
        waCard.add(btnKirimWa, BorderLayout.SOUTH);

        bottomGrid.add(actionCard);
        bottomGrid.add(waCard);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, bottomGrid);
        splitPane.setDividerLocation(310);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setBackground(PastelTheme.BG_BASE);

        add(splitPane, BorderLayout.CENTER);
    }

    private void aksiLunasiPesanan() {
        JastipOrder o = getOrderTerpilih();
        if (o == null) return;
        manager.lunasiOrder(o.getKodeOrder());
        onDataChanged.run();
        pilihUlangBaris(o.getKodeOrder());
        JOptionPane.showMessageDialog(this, "Pembayaran " + o.getNamaPembeli() + " ditandai LUNAS.", "Pelunasan Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void aksiTandaiSiapDikirim() {
        JastipOrder o = getOrderTerpilih();
        if (o == null) return;
        String resi = manager.tandaiSiapDikirim(o.getKodeOrder());
        onDataChanged.run();
        pilihUlangBaris(o.getKodeOrder());
        JOptionPane.showMessageDialog(this,
                "Status diubah ke Siap Dikirim.\nNomor resi lokal otomatis: " + resi,
                "Resi Lokal Dibuat", JOptionPane.INFORMATION_MESSAGE);
    }

    private void aksiTandaiDikirim() {
        JastipOrder o = getOrderTerpilih();
        if (o == null) return;

        String defaultResi = o.getResiLokal().equals("-") ? manager.generateResiOtomatis() : o.getResiLokal();
        String resiFinal = JOptionPane.showInputDialog(
                this,
                "Konfirmasi atau ubah nomor resi lokal:",
                defaultResi
        );
        if (resiFinal != null) {
            manager.tandaiDikirim(o.getKodeOrder(), resiFinal);
            onDataChanged.run();
            pilihUlangBaris(o.getKodeOrder());
        }
    }

    private void aksiTandaiSampai() {
        JastipOrder o = getOrderTerpilih();
        if (o == null) return;
        manager.tandaiSampai(o.getKodeOrder());
        onDataChanged.run();
        pilihUlangBaris(o.getKodeOrder());
    }

    private void aksiBukaWhatsApp() {
        JastipOrder o = getOrderTerpilih();
        if (o == null) return;

        String pesan = txtPesanWa.getText();
        try {
            String encoded = URLEncoder.encode(pesan, StandardCharsets.UTF_8);
            String url = "https://wa.me/" + o.getNoWa() + "?text=" + encoded;

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                salinKeClipboard(pesan);
                JOptionPane.showMessageDialog(this,
                        "Browser otomatis tidak tersedia. Teks pesan telah disalin ke Clipboard!\nNomor tujuan: +" + o.getNoWa(),
                        "Pesan Disalin", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            salinKeClipboard(pesan);
            JOptionPane.showMessageDialog(this,
                    "Gagal membuka browser (" + ex.getMessage() + ").\nTeks pesan sudah disalin ke Clipboard untuk ditempel ke WhatsApp.",
                    "Info WhatsApp", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void salinKeClipboard(String teks) {
        StringSelection selection = new StringSelection(teks);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
    }

    private JastipOrder getOrderTerpilih() {
        int row = tabelPengiriman.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu pesanan di tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        String kode = modelPengiriman.getValueAt(row, 0).toString();
        return manager.getOrderByKode(kode);
    }

    private void pilihUlangBaris(String kodeOrder) {
        for (int i = 0; i < modelPengiriman.getRowCount(); i++) {
            if (modelPengiriman.getValueAt(i, 0).toString().equals(kodeOrder)) {
                tabelPengiriman.setRowSelectionInterval(i, i);
                perbaruiPanelWhatsApp();
                break;
            }
        }
    }

    private void perbaruiPanelWhatsApp() {
        int row = tabelPengiriman.getSelectedRow();
        if (row == -1) {
            lblDetailInfo.setText("<html><span style='color:#655B80;'>Pilih salah satu baris pesanan di tabel atas untuk memproses pelunasan, resi otomatis, atau menghubungi pembeli.</span></html>");
            lblKondisiWa.setText("Belum Dipilih");
            lblKondisiWa.setBackground(PastelTheme.LILAC_TINT);
            lblKondisiWa.setForeground(PastelTheme.TEXT_PLUM);
            txtPesanWa.setText("Pilih pesanan di tabel atas untuk melihat draft pesan WhatsApp otomatis...");
            return;
        }

        String kode = modelPengiriman.getValueAt(row, 0).toString();
        JastipOrder o = manager.getOrderByKode(kode);
        if (o == null) return;

        lblDetailInfo.setText("<html><b>" + o.getNamaPembeli() + "</b> (" + o.getKodeOrder() + ")<br>"
                + "Barang: " + o.getNamaBarang() + " (" + o.getQty() + " pcs)<br>"
                + "Total: <b>" + PastelTheme.formatRupiah(o.getTotalTagihan()) + "</b> | Sisa Bayar: <b>" + PastelTheme.formatRupiah(o.getSisaPembayaran()) + "</b><br>"
                + "Status: <b>" + o.getStatusOrder() + "</b> | Resi: <b>" + o.getResiLokal() + "</b></html>");

        if (o.getStatusOrder().equalsIgnoreCase("Sampai")) {
            lblKondisiWa.setText("Konfirmasi Sampai");
            lblKondisiWa.setBackground(PastelTheme.MINT_BG);
            lblKondisiWa.setForeground(PastelTheme.MINT_FG);
        } else if (o.getStatusOrder().equalsIgnoreCase("Dikirim")) {
            lblKondisiWa.setText("Info Paket Dikirim");
            lblKondisiWa.setBackground(PastelTheme.SKY_BG);
            lblKondisiWa.setForeground(PastelTheme.SKY_FG);
        } else if (o.getSisaPembayaran() == 0) {
            lblKondisiWa.setText("Konfirmasi Lunas");
            lblKondisiWa.setBackground(PastelTheme.MINT_BG);
            lblKondisiWa.setForeground(PastelTheme.MINT_FG);
        } else {
            lblKondisiWa.setText("Tagih Pelunasan");
            lblKondisiWa.setBackground(PastelTheme.BUTTER_BG);
            lblKondisiWa.setForeground(PastelTheme.BUTTER_FG);
        }

        txtPesanWa.setText(manager.buatPesanWhatsApp(o));
    }

    public void refreshData() {
        modelPengiriman.setRowCount(0);
        boolean filterAktif = chkHanyaTindakLanjut != null && chkHanyaTindakLanjut.isSelected();

        for (JastipOrder o : manager.getSemuaOrder()) {
            boolean butuhTindakLanjut = o.getSisaPembayaran() > 0 || !o.getStatusOrder().equalsIgnoreCase("Sampai");
            if (filterAktif && !butuhTindakLanjut) continue;

            modelPengiriman.addRow(new Object[]{
                    o.getKodeOrder(),
                    o.getNamaPembeli(),
                    "+" + o.getNoWa(),
                    o.getNamaBarang() + " (" + o.getQty() + "x)",
                    PastelTheme.formatRupiah(o.getTotalTagihan()),
                    PastelTheme.formatRupiah(o.getDpAwal()),
                    PastelTheme.formatRupiah(o.getSisaPembayaran()),
                    o.getStatusPembayaran(),
                    o.getStatusOrder(),
                    o.getResiLokal()
            });
        }
    }
}
