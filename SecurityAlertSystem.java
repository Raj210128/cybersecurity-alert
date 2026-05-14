import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SecurityAlertSystem extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────
    private static final Color BG_DARK    = new Color(10,  14,  26);
    private static final Color BG_PANEL   = new Color(16,  22,  40);
    private static final Color BG_CARD    = new Color(22,  30,  55);
    private static final Color ACCENT     = new Color(0,  200, 255);
    private static final Color RED_CRIT   = new Color(255,  60,  80);
    private static final Color ORG_HIGH   = new Color(255, 140,  40);
    private static final Color YLW_MED    = new Color(255, 210,  50);
    private static final Color GRN_LOW    = new Color(60,  210, 130);
    private static final Color TXT_MAIN   = new Color(210, 225, 255);
    private static final Color TXT_DIM    = new Color(100, 120, 160);
    private static final Font  MONO       = new Font("Monospaced", Font.PLAIN, 12);
    private static final Font  MONO_B     = new Font("Monospaced", Font.BOLD,  13);
    private static final Font  SANS       = new Font("SansSerif",  Font.PLAIN, 12);
    private static final Font  SANS_B     = new Font("SansSerif",  Font.BOLD,  13);

    // ── Model ─────────────────────────────────────────────────────────────
    private final AlertManager manager = new AlertManager();

    // ── Table ─────────────────────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable            alertTable;

    // ── Critical panel ───────────────────────────────────────────────────
    private JTextArea criticalArea;

    // ── Stats labels ─────────────────────────────────────────────────────
    private JLabel lblTotal, lblCritical, lblHigh, lblMedium, lblLow;

    // ── Input field ──────────────────────────────────────────────────────
    private JTextField inputField;

    // ── Status bar ───────────────────────────────────────────────────────
    private JLabel statusBar;

    // ─────────────────────────────────────────────────────────────────────
    public SecurityAlertSystem() {
        super("⚡ CyberShield – Security Alert Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        manager.loadSampleAlerts();
        refreshTable();
        refreshCritical();
        updateStats();
        setStatus("System initialised – " + manager.getTotalCount() + " alerts loaded.");
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TOP BAR
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ACCENT));
        bar.setPreferredSize(new Dimension(0, 60));

        // Logo
        JLabel logo = new JLabel("  ⚡ CYBERSHIELD ALERT SYSTEM");
        logo.setFont(new Font("Monospaced", Font.BOLD, 18));
        logo.setForeground(ACCENT);
        bar.add(logo, BorderLayout.WEST);

        // Stats row
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 12));
        stats.setOpaque(false);
        lblTotal    = statLabel("TOTAL",    "0", TXT_MAIN);
        lblCritical = statLabel("CRITICAL", "0", RED_CRIT);
        lblHigh     = statLabel("HIGH",     "0", ORG_HIGH);
        lblMedium   = statLabel("MEDIUM",   "0", YLW_MED);
        lblLow      = statLabel("LOW",      "0", GRN_LOW);
        stats.add(lblTotal); stats.add(sep());
        stats.add(lblCritical); stats.add(sep());
        stats.add(lblHigh); stats.add(sep());
        stats.add(lblMedium); stats.add(sep());
        stats.add(lblLow);
        bar.add(stats, BorderLayout.EAST);
        return bar;
    }

    private JLabel statLabel(String title, String val, Color c) {
        JLabel l = new JLabel(title + ": " + val);
        l.setFont(MONO_B);
        l.setForeground(c);
        return l;
    }
    private JLabel sep() {
        JLabel l = new JLabel("|");
        l.setForeground(TXT_DIM);
        return l;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CENTER SPLIT
    // ══════════════════════════════════════════════════════════════════════
    private JSplitPane buildCenter() {
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                       buildLeftPanel(), buildRightPanel());
        sp.setDividerLocation(820);
        sp.setDividerSize(4);
        sp.setBorder(null);
        sp.setBackground(BG_DARK);
        return sp;
    }

    // ── LEFT: table + input ───────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(10, 10, 10, 6));

        // Section header
        p.add(sectionHeader("📋 ALL ALERTS"), BorderLayout.NORTH);
        p.add(buildTableScroll(),             BorderLayout.CENTER);
        p.add(buildInputPanel(),              BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane buildTableScroll() {
        String[] cols = {"ID", "Severity", "Type", "Message", "Timestamp"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        alertTable = new JTable(tableModel);
        styleTable(alertTable);

        JScrollPane sp = new JScrollPane(alertTable);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(new Color(30, 45, 80)));
        return sp;
    }

    private void styleTable(JTable t) {
        t.setBackground(BG_CARD);
        t.setForeground(TXT_MAIN);
        t.setFont(MONO);
        t.setRowHeight(26);
        t.setGridColor(new Color(30, 45, 80));
        t.setSelectionBackground(new Color(0, 80, 130));
        t.setSelectionForeground(Color.WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(new Color(12, 20, 40));
        t.getTableHeader().setForeground(ACCENT);
        t.getTableHeader().setFont(MONO_B);
        t.setDefaultRenderer(Object.class, new AlertCellRenderer());

        // column widths
        int[] widths = {80, 80, 120, 340, 150};
        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    private JPanel buildInputPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(6, 0, 0, 0));

        inputField = new JTextField();
        inputField.setBackground(BG_CARD);
        inputField.setForeground(TXT_MAIN);
        inputField.setCaretColor(ACCENT);
        inputField.setFont(MONO);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT),
                new EmptyBorder(4, 8, 4, 8)));
        inputField.setToolTipText("Type alert message, e.g.  ALERT: Suspicious login attempt");
        inputField.addActionListener(e -> addAlert());

        JButton addBtn  = actionButton("➕ Add Alert",    ACCENT,    e -> addAlert());
        JButton delBtn  = actionButton("🗑 Delete",       RED_CRIT,  e -> deleteSelected());
        JButton clrBtn  = actionButton("🔄 Clear All",   ORG_HIGH,  e -> clearAll());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btns.setOpaque(false);
        btns.add(addBtn); btns.add(delBtn); btns.add(clrBtn);

        p.add(inputField, BorderLayout.CENTER);
        p.add(btns,       BorderLayout.EAST);
        return p;
    }

    // ── RIGHT: critical alerts ────────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(10, 6, 10, 10));

        p.add(sectionHeader("🚨 CRITICAL / HIGH ALERTS"), BorderLayout.NORTH);

        criticalArea = new JTextArea();
        criticalArea.setBackground(new Color(30, 8, 12));
        criticalArea.setForeground(RED_CRIT);
        criticalArea.setFont(MONO);
        criticalArea.setEditable(false);
        criticalArea.setLineWrap(true);
        criticalArea.setWrapStyleWord(true);
        criticalArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane sp = new JScrollPane(criticalArea);
        sp.setBorder(BorderFactory.createLineBorder(RED_CRIT, 1));
        p.add(sp, BorderLayout.CENTER);

        // Legend card
        p.add(buildLegend(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildLegend() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 45, 80)),
                new EmptyBorder(10, 12, 10, 12)));

        card.add(legendRow("Data Structure:", "LinkedHashMap<String, SecurityAlert>", TXT_MAIN));
        card.add(Box.createVerticalStrut(4));
        card.add(legendRow("Significance:",   "O(1) lookup + insertion-order preserved", TXT_DIM));
        card.add(Box.createVerticalStrut(4));
        card.add(legendRow("String ops:",     "substring() for type extraction", TXT_DIM));
        card.add(Box.createVerticalStrut(4));
        card.add(legendRow("Formatting:",     "StringBuffer for alert messages", TXT_DIM));
        return card;
    }

    private JLabel legendRow(String k, String v, Color c) {
        JLabel l = new JLabel("<html><b><font color='#00c8ff'>" + k + "</font></b>  " + v + "</html>");
        l.setForeground(c);
        l.setFont(SANS);
        return l;
    }

    // ── Status bar ────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(8, 12, 22));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 45, 80)));
        bar.setPreferredSize(new Dimension(0, 28));

        statusBar = new JLabel("  Ready");
        statusBar.setFont(MONO);
        statusBar.setForeground(TXT_DIM);
        bar.add(statusBar, BorderLayout.WEST);

        JLabel ver = new JLabel("CyberShield v1.0  ");
        ver.setFont(MONO);
        ver.setForeground(TXT_DIM);
        bar.add(ver, BorderLayout.EAST);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════════════
    private void addAlert() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            setStatus("⚠ Please enter an alert message."); return;
        }
        if (!text.toUpperCase().startsWith("ALERT:"))
            text = "ALERT: " + text;

        SecurityAlert a = manager.addAlert(text);
        addRow(a);
        refreshCritical();
        updateStats();
        inputField.setText("");
        setStatus("✔ Added " + a.getAlertId() + " [" + a.getSeverity() + "]");
        scrollToBottom();
    }

    private void deleteSelected() {
        int row = alertTable.getSelectedRow();
        if (row < 0) { setStatus("⚠ Select an alert to delete."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        manager.removeAlert(id);
        tableModel.removeRow(row);
        refreshCritical();
        updateStats();
        setStatus("🗑 Deleted alert " + id);
    }

    private void clearAll() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Clear ALL alerts?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        while (tableModel.getRowCount() > 0) {
            String id = (String) tableModel.getValueAt(0, 0);
            manager.removeAlert(id);
            tableModel.removeRow(0);
        }
        refreshCritical();
        updateStats();
        setStatus("🔄 All alerts cleared.");
    }

    // ══════════════════════════════════════════════════════════════════════
    //  REFRESH HELPERS
    // ══════════════════════════════════════════════════════════════════════
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (SecurityAlert a : manager.getAllAlerts()) addRow(a);
    }

    private void addRow(SecurityAlert a) {
        tableModel.addRow(new Object[]{
            a.getAlertId(), a.getSeverity(), a.getAlertType(),
            a.getMessage(), a.getTimestamp()
        });
    }

    // Task 4 – display critical alerts
    private void refreshCritical() {
        StringBuffer sb = new StringBuffer();
        sb.append("═══ CRITICAL & HIGH SEVERITY ALERTS ═══\n\n");
        java.util.List<SecurityAlert> list = manager.getCriticalAlerts();
        if (list.isEmpty()) {
            sb.append("  No critical alerts at this time.\n");
        } else {
            for (SecurityAlert a : list) {
                sb.append(a.getFormattedMessage()).append("\n");
                sb.append("─────────────────────────────────────────────────────\n");
            }
        }
        criticalArea.setText(sb.toString());
        criticalArea.setCaretPosition(0);
    }

    private void updateStats() {
        lblTotal.setText   ("TOTAL: "    + manager.getTotalCount());
        lblCritical.setText("CRITICAL: " + manager.getCountBySeverity("CRITICAL"));
        lblHigh.setText    ("HIGH: "     + manager.getCountBySeverity("HIGH"));
        lblMedium.setText  ("MEDIUM: "   + manager.getCountBySeverity("MEDIUM"));
        lblLow.setText     ("LOW: "      + manager.getCountBySeverity("LOW"));
    }

    private void scrollToBottom() {
        int last = tableModel.getRowCount() - 1;
        if (last >= 0) alertTable.scrollRectToVisible(alertTable.getCellRect(last, 0, true));
    }

    private void setStatus(String msg) { statusBar.setText("  " + msg); }

    // ══════════════════════════════════════════════════════════════════════
    //  UTIL WIDGETS
    // ══════════════════════════════════════════════════════════════════════
    private JLabel sectionHeader(String title) {
        JLabel l = new JLabel(title);
        l.setFont(SANS_B);
        l.setForeground(ACCENT);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        return l;
    }

    private JButton actionButton(String label, Color fg, ActionListener al) {
        JButton b = new JButton(label);
        b.setFont(SANS_B);
        b.setForeground(fg);
        b.setBackground(BG_CARD);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fg),
                new EmptyBorder(4, 10, 4, 10)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(al);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 40)); }
            public void mouseExited (MouseEvent e) { b.setBackground(BG_CARD); }
        });
        return b;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CUSTOM CELL RENDERER
    // ══════════════════════════════════════════════════════════════════════
    private class AlertCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            JLabel c = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);
            c.setBorder(new EmptyBorder(0, 6, 0, 6));
            c.setFont(MONO);

            String sev = (String) table.getValueAt(row, 1);
            Color  fg  = switch (sev) {
                case "CRITICAL" -> RED_CRIT;
                case "HIGH"     -> ORG_HIGH;
                case "MEDIUM"   -> YLW_MED;
                default          -> GRN_LOW;
            };

            if (isSelected) {
                c.setBackground(new Color(0, 80, 130));
                c.setForeground(Color.WHITE);
            } else {
                c.setBackground(row % 2 == 0 ? BG_CARD : new Color(18, 26, 48));
                c.setForeground(col == 1 ? fg : TXT_MAIN);
                if (col == 1) c.setFont(MONO_B);
            }
            return c;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Apply a dark LAF if available
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new SecurityAlertSystem().setVisible(true));
    }
}
