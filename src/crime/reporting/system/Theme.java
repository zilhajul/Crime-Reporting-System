package crime.reporting.system;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class Theme {

    // ── Palette ──────────────────────────────────────────────
    public static final Color BG_DARK    = new Color(12, 18, 33);
    public static final Color BG_PANEL   = new Color(20, 28, 48);
    public static final Color BG_CARD    = new Color(28, 38, 62);
    public static final Color ROW_ALT    = new Color(33, 45, 72);
    public static final Color ACCENT_RED = new Color(215, 45, 45);
    public static final Color ACCENT_BLUE= new Color(50, 120, 215);
    public static final Color ACCENT_GREEN=new Color(35, 175, 95);
    public static final Color ACCENT_GOLD = new Color(210, 155, 25);
    public static final Color TEXT_WHITE = new Color(228, 233, 245);
    public static final Color TEXT_GRAY  = new Color(130, 145, 170);
    public static final Color BORDER_COL = new Color(45, 60, 95);

    public static final Color STATUS_PENDING  = new Color(215, 155, 25);
    public static final Color STATUS_RESOLVED = new Color(35, 175, 95);
    public static final Color STATUS_CLOSED   = new Color(100, 110, 135);

    // ── Fonts ─────────────────────────────────────────────────
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEAD  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 13);

    // ── Builders ──────────────────────────────────────────────

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_BOLD);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            Color orig = bg;
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(orig.brighter()); }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(orig); }
        });
        return b;
    }

    public static JTextField textField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(BG_CARD);
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return tf;
    }

    public static JPasswordField passwordField(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        pf.setBackground(BG_CARD);
        pf.setForeground(TEXT_WHITE);
        pf.setCaretColor(TEXT_WHITE);
        pf.setFont(FONT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return pf;
    }

    public static JTextArea textArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setBackground(BG_CARD);
        ta.setForeground(TEXT_WHITE);
        ta.setCaretColor(TEXT_WHITE);
        ta.setFont(FONT_BODY);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return ta;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JComboBox<String> comboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_WHITE);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COL, 1));
        return cb;
    }

    /** Styled table with dark theme */
    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_WHITE);
        table.setBackground(BG_CARD);
        table.setSelectionBackground(new Color(55, 85, 145));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(38, 50, 78));
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(BG_PANEL);
        table.getTableHeader().setForeground(TEXT_GRAY);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER_COL));
        table.setIntercellSpacing(new Dimension(0, 1));

        // Default renderer with alternating rows
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) { setBackground(r%2==0 ? BG_CARD : ROW_ALT); setForeground(TEXT_WHITE); }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
    }

    /** Status badge renderer */
    public static TableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String val = v == null ? "" : v.toString();
                setHorizontalAlignment(CENTER);
                setFont(FONT_BOLD);
                if (!sel) {
                    setBackground(r%2==0 ? BG_CARD : ROW_ALT);
                    setForeground(switch(val) {
                        case "Resolved" -> STATUS_RESOLVED;
                        case "Closed"   -> STATUS_CLOSED;
                        default          -> STATUS_PENDING;
                    });
                }
                setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
                return this;
            }
        };
    }

    /** Stat card panel used in dashboards */
    public static JPanel statCard(String icon, String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        card.add(iconLbl, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel titleLbl = label(title, FONT_SMALL, TEXT_GRAY);
        JLabel valueLbl = label(value,  new Font("Segoe UI", Font.BOLD, 22), accent);
        text.add(titleLbl);
        text.add(valueLbl);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    public static JScrollPane scrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(BG_CARD);
        sp.setBackground(BG_DARK);
        return sp;
    }
}
