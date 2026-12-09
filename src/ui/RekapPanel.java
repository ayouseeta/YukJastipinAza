package ui;

import data.OrderManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.JastipOrder;
import utils.ValidationException;

public class RekapPanel extends JPanel {
    private final OrderManager manager;
    private final Consumer<JastipOrder> onEditOrder;
    private final Runnable onDataChanged;

    private JTextField txtCari;
    private JTable tabelRekap;
    private DefaultTableModel modelRekap;

    private JLabel lblStatOrder;
    private JLabel lblStatOmzet;
    private JLabel lblStatSisa;
    private JLabel lblStatProfit;

    public RekapPanel(OrderManager manager, Consumer<JastipOrder> onEditOrder, Runnable onDataChanged) {
        this.manager = manager;
        this.onEditOrder = onEditOrder;
        this.onDataChanged = onDataChanged;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(PastelTheme.BG_BASE);
        setBorder(BorderFactory.createEmptyBorder(14, 4, 4, 4));

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        statsGrid.setBackground(PastelTheme.BG_BASE);

        lblStatOrder = new JLabel("0 Order");
        lblStatOmzet = new JLabel("Rp0");
        lblStatSisa = new JLabel("Rp0");
        lblStatProfit = new JLabel("Rp0");

        statsGrid.add(PastelTheme.createMetricCard("Total Pesanan", lblStatOrder, PastelTheme.LILAC_TINT, PastelTheme.TEXT_PLUM));
        statsGrid.add(PastelTheme.createMetricCard("Total Omzet", lblStatOmzet, PastelTheme.SKY_BG, PastelTheme.SKY_FG));
        statsGrid.add(PastelTheme.createMetricCard("Sisa Tagihan", lblStatSisa, PastelTheme.BUTTER_BG, PastelTheme.BUTTER_FG));
        statsGrid.add(PastelTheme.createMetricCard("Estimasi Profit Fee", lblStatProfit, PastelTheme.MINT_BG, PastelTheme.MINT_FG));

        add(statsGrid, BorderLayout.NORTH);

        JPanel tableCard = new JPanel(new BorderLayout(10, 10));
        tableCard.setBackground(PastelTheme.CARD_SURFACE);
        tableCard.setBorder(PastelTheme.createCardBorder());

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(PastelTheme.CARD_SURFACE);

        JLabel lblHint = new JLabel("Daftar Semua Pesanan (Klik 2x pada baris untuk mengedit)");
        lblHint.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblHint.setForeground(PastelTheme.TEXT_PLUM);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setBackground(PastelTheme.CARD_SURFACE);
        searchBox.add(PastelTheme.createLabelMuted("Cari:"));
        txtCari = PastelTheme.createTextField("");
        txtCari.setPreferredSize(new Dimension(240, 30));
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        searchBox.add(txtCari);

        topBar.add(lblHint, BorderLayout.WEST);
        topBar.add(searchBox, BorderLayout.EAST);

        String[] kolom = {
            "Kode", "Pembeli", "Barang (Qty)",
            "Subtotal", "Fee 15%", "Total",
            "DP", "Sisa", "Bayar", "Status", "Resi"
        };
        modelRekap = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tabelRekap = new JTable(modelRekap);
        PastelTheme.styleTable(tabelRekap);
        tabelRekap.getColumnModel().getColumn(8).setCellRenderer(new PastelTheme.PastelStatusRenderer());
        tabelRekap.getColumnModel().getColumn(9).setCellRenderer(new PastelTheme.PastelStatusRenderer());

        tabelRekap.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) aksiEdit();
            }
        });

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        bottomBar.setBackground(PastelTheme.CARD_SURFACE);

        PastelTheme.RoundedButton btnEdit = new PastelTheme.RoundedButton("Edit Pesanan Terpilih", PastelTheme.LILAC_TINT, PastelTheme.TEXT_PLUM);
        PastelTheme.RoundedButton btnHapus = new PastelTheme.RoundedButton("Hapus Pesanan", PastelTheme.ROSE_BG, PastelTheme.ROSE_FG);

        btnEdit.addActionListener(e -> aksiEdit());
        btnHapus.addActionListener(e -> aksiHapus());

        bottomBar.add(btnEdit);
        bottomBar.add(btnHapus);

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(PastelTheme.createStyledScrollPane(tabelRekap), BorderLayout.CENTER);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    private void aksiEdit() {
        int row = tabelRekap.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris pesanan terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String kode = modelRekap.getValueAt(row, 0).toString();
        JastipOrder order = manager.getOrderByKode(kode);
        if (order != null) {
            onEditOrder.accept(order);
        }
    }

    private void aksiHapus() {
        int row = tabelRekap.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan yang ingin dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String kode = modelRekap.getValueAt(row, 0).toString();
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus pesanan " + kode + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                manager.hapusOrder(kode);
                onDataChanged.run();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        String keyword = (txtCari != null) ? txtCari.getText() : "";
        List<JastipOrder> hasilCari = manager.cariOrder(keyword);

        modelRekap.setRowCount(0);
        for (JastipOrder o : hasilCari) {
            modelRekap.addRow(new Object[]{
                    o.getKodeOrder(),
                    o.getNamaPembeli(),
                    o.getNamaBarang() + " (" + o.getQty() + "x)",
                    PastelTheme.formatRupiah(o.getSubtotalBarang()),
                    PastelTheme.formatRupiah(o.getFeeJastip()),
                    PastelTheme.formatRupiah(o.getTotalTagihan()),
                    PastelTheme.formatRupiah(o.getDpAwal()),
                    PastelTheme.formatRupiah(o.getSisaPembayaran()),
                    o.getStatusPembayaran(),
                    o.getStatusOrder(),
                    o.getResiLokal()
            });
        }

        lblStatOrder.setText(manager.getSemuaOrder().size() + " Order");
        lblStatOmzet.setText(PastelTheme.formatRupiah(manager.getTotalOmzet()));
        lblStatSisa.setText(PastelTheme.formatRupiah(manager.getTotalSisaTagihan()));
        lblStatProfit.setText(PastelTheme.formatRupiah(manager.getTotalEstimasiProfit()));
    }
}
