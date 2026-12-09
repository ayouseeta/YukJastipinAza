package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class PastelTheme {
    public static final Color BG_BASE = Color.decode("#EAE5F7");         
    public static final Color CARD_SURFACE = Color.decode("#F3EFFB");    
    public static final Color INPUT_SURFACE = Color.decode("#F8F6FD");   
    public static final Color LILAC_TINT = Color.decode("#DFD7F4");      
    public static final Color ROW_ALT = Color.decode("#ECE7F8");         
    public static final Color BORDER_SOFT = Color.decode("#CEC4EA");     
    public static final Color ACCENT_LAVENDER = Color.decode("#8D7AC9"); 
    public static final Color ACCENT_DARK = Color.decode("#6F5BB5");     
    public static final Color TEXT_PLUM = Color.decode("#38304D");       
    public static final Color TEXT_MUTED = Color.decode("#655B80");      

    public static final Color MINT_BG = Color.decode("#D6F0DC");
    public static final Color MINT_FG = Color.decode("#275E45");
    public static final Color BUTTER_BG = Color.decode("#FAF0C8");
    public static final Color BUTTER_FG = Color.decode("#7D5F08");
    public static final Color ROSE_BG = Color.decode("#F7D8DF");
    public static final Color ROSE_FG = Color.decode("#9B3347");
    public static final Color SKY_BG = Color.decode("#D7EAFB");
    public static final Color SKY_FG = Color.decode("#25537C");
    public static final Color PERIWINKLE_BG = Color.decode("#E2DCF8");
    public static final Color PERIWINKLE_FG = Color.decode("#4E3C8C");

    private static final NumberFormat FORMAT_RP;

    static {
        FORMAT_RP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        FORMAT_RP.setMaximumFractionDigits(0);
    }

    public static String formatRupiah(long nominal) {
        return FORMAT_RP.format(nominal);
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        );
    }

    public static JTextField createTextField(String initialText) {
        JTextField tf = new JTextField(initialText);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(TEXT_PLUM);
        tf.setBackground(INPUT_SURFACE);
        tf.setCaretColor(ACCENT_DARK);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    public static void styleComboBox(JComboBox<String> cmb) {
        cmb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmb.setForeground(TEXT_PLUM);
        cmb.setBackground(INPUT_SURFACE);
    }

    public static JLabel createLabelMuted(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    public static JLabel createLabelBold(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_PLUM);
        return lbl;
    }

    public static JLabel createValueLabel(String text, boolean bold) {
        JLabel lbl = new JLabel(text, SwingConstants.RIGHT);
        lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 13));
        lbl.setForeground(TEXT_PLUM);
        return lbl;
    }

    public static JPanel createMetricCard(String title, JLabel valueLabel, Color badgeBg, Color badgeFg) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        valueLabel.setForeground(badgeFg);
        valueLabel.setOpaque(true);
        valueLabel.setBackground(badgeBg);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBackground(CARD_SURFACE);
        scroll.getViewport().setBackground(CARD_SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));
        return scroll;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT_PLUM);
        table.setBackground(CARD_SURFACE);
        table.setGridColor(LILAC_TINT);
        table.setSelectionBackground(LILAC_TINT);
        table.setSelectionForeground(TEXT_PLUM);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_SURFACE : ROW_ALT);
                    c.setForeground(TEXT_PLUM);
                }
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setBackground(LILAC_TINT);
        header.setForeground(TEXT_PLUM);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 34));
    }

    // inheritance dan polymorphism
    public static class RoundedButton extends JButton {
        private final Color bgColor;

        public RoundedButton(String text, Color bgColor, Color fgColor) {
            super(text);
            this.bgColor = bgColor;
            setForeground(fgColor);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? bgColor.darker() : bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class PastelStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setOpaque(true);

            String status = (value != null) ? value.toString() : "";
            if (status.equalsIgnoreCase("Lunas") || status.equalsIgnoreCase("Sampai")) {
                lbl.setBackground(MINT_BG);
                lbl.setForeground(MINT_FG);
            } else if (status.equalsIgnoreCase("Dikirim")) {
                lbl.setBackground(SKY_BG);
                lbl.setForeground(SKY_FG);
            } else if (status.equalsIgnoreCase("Siap Dikirim")) {
                lbl.setBackground(PERIWINKLE_BG);
                lbl.setForeground(PERIWINKLE_FG);
            } else if (status.equalsIgnoreCase("Belum Bayar")) {
                lbl.setBackground(ROSE_BG);
                lbl.setForeground(ROSE_FG);
            } else {
                lbl.setBackground(BUTTER_BG);
                lbl.setForeground(BUTTER_FG);
            }
            return lbl;
        }
    }
}
