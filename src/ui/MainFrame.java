package ui;

import data.OrderManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;

public class MainFrame extends JFrame {
    private static final String FILE_CSV = "data_jastip.csv";

    private final OrderManager manager;
    private JTabbedPane tabbedPane;

    private FormOrderPanel formPanel;
    private RekapPanel rekapPanel;
    private PengirimanPanel pengirimanPanel;

    public MainFrame() {
        this.manager = new OrderManager();
        initUI();
        muatDataAwal();
    }

    private void initUI() {
        setTitle("Yuk Jastipin Aza");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(PastelTheme.BG_BASE);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(PastelTheme.BG_BASE);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        root.add(buatHeader(), BorderLayout.NORTH);

        formPanel = new FormOrderPanel(manager, this::refreshAllTabs);

        rekapPanel = new RekapPanel(
                manager,
                orderToEdit -> {
                    formPanel.muatOrderUntukEdit(orderToEdit);
                    tabbedPane.setSelectedIndex(0);
                },
                () -> {
                    refreshAllTabs();
                    if (manager.getOrderByKode(formPanel.getKodeSedangDiedit()) == null) {
                        formPanel.resetForm();
                    }
                }
        );

        pengirimanPanel = new PengirimanPanel(manager, this::refreshAllTabs);

        UIManager.put("TabbedPane.selected", PastelTheme.CARD_SURFACE);
        UIManager.put("TabbedPane.contentAreaColor", PastelTheme.BG_BASE);
        UIManager.put("TabbedPane.background", PastelTheme.LILAC_TINT);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.setForeground(PastelTheme.TEXT_PLUM);
        tabbedPane.setBackground(PastelTheme.LILAC_TINT);

        tabbedPane.addTab("  Buat & Edit Pesanan  ", formPanel);
        tabbedPane.addTab("  Rekap Pemesanan  ", rekapPanel);
        tabbedPane.addTab("  Pembayaran & Pengiriman  ", pengirimanPanel);

        root.add(tabbedPane, BorderLayout.CENTER);
        add(root);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(PastelTheme.CARD_SURFACE);
        header.setBorder(PastelTheme.createCardBorder());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setBackground(PastelTheme.CARD_SURFACE);

        JLabel lblTitle = new JLabel("Yuk Jastipin Aza");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblTitle.setForeground(PastelTheme.TEXT_PLUM);

        JLabel lblSub = new JLabel("Kelola order jastip luar negeri");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(PastelTheme.TEXT_MUTED);

        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JPanel aksiCsv = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        aksiCsv.setBackground(PastelTheme.CARD_SURFACE);

        PastelTheme.RoundedButton btnMuat = new PastelTheme.RoundedButton("Muat CSV", PastelTheme.LILAC_TINT, PastelTheme.TEXT_PLUM);
        PastelTheme.RoundedButton btnSimpan = new PastelTheme.RoundedButton("Simpan ke CSV", PastelTheme.ACCENT_LAVENDER, Color.WHITE);

        btnMuat.addActionListener(e -> aksiMuatCsv());
        btnSimpan.addActionListener(e -> aksiSimpanCsv());

        aksiCsv.add(btnMuat);
        aksiCsv.add(btnSimpan);

        header.add(titleBox, BorderLayout.WEST);
        header.add(aksiCsv, BorderLayout.EAST);
        return header;
    }

    private void refreshAllTabs() {
        rekapPanel.refreshData();
        pengirimanPanel.refreshData();
    }

    private void aksiSimpanCsv() {
        try {
            manager.simpanKeCsv(FILE_CSV);
            JOptionPane.showMessageDialog(this,
                    "Seluruh data pesanan berhasil disimpan ke file " + FILE_CSV,
                    "Simpan CSV Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan file CSV: " + ex.getMessage(),
                    "Error File I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiMuatCsv() {
        try {
            boolean ada = manager.muatDariCsv(FILE_CSV);
            if (!ada) {
                JOptionPane.showMessageDialog(this,
                        "File " + FILE_CSV + " belum ditemukan. Klik 'Simpan ke CSV' terlebih dahulu.",
                        "File Belum Ada", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshAllTabs();
            formPanel.resetForm();
            JOptionPane.showMessageDialog(this,
                    "Data berhasil dimuat ulang dari " + FILE_CSV,
                    "Muat CSV Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal membaca CSV: " + ex.getMessage(),
                    "Error File I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatDataAwal() {
        try {
            boolean ada = manager.muatDariCsv(FILE_CSV);
            if (!ada) manager.isiDataContohAwal();
        } catch (IOException | IllegalArgumentException ex) {
            manager.isiDataContohAwal();
        }
        refreshAllTabs();
    }
}
