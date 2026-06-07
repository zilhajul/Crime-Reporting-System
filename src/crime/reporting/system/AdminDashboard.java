package crime.reporting.system;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {

    private User admin;
    private CrimeDAO crimeDAO = new CrimeDAO();
    private UserDAO  userDAO  = new UserDAO();

    private JPanel  contentArea;
    private CardLayout cards = new CardLayout();

    // Crime panel components
    private JTable crimeTable;
    private DefaultTableModel crimeModel;
    private JTextField searchField;

    // User panel components
    private JTable userTable;
    private DefaultTableModel userModel;

    // Stat labels
    private JLabel lblTotal, lblPending, lblResolved, lblUsers;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard — " + admin.getFullName());
        setSize(1150, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_DARK);

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(cards);
        contentArea.setBackground(Theme.BG_DARK);
        contentArea.add(buildStatsPanel(),  "stats");
        contentArea.add(buildCrimePanel(),  "crimes");
        contentArea.add(buildUsersPanel(),  "users");
        add(contentArea, BorderLayout.CENTER);

        refreshStats();
        loadCrimes(crimeDAO.getAllCrimes());
        loadUsers();
        showCard("stats");
        setVisible(true);
    }

    // ── HEADER ─────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Theme.BG_PANEL);
        h.setPreferredSize(new Dimension(0, 60));
        h.setBorder(BorderFactory.createMatteBorder(0,0,2,0,Theme.ACCENT_RED));

        JLabel logo = Theme.label("  🚨  Crime Reporting System", Theme.FONT_TITLE, Theme.TEXT_WHITE);
        h.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        right.setOpaque(false);
        right.add(Theme.label("🛡️  Admin: " + admin.getFullName(), Theme.FONT_BOLD, Theme.ACCENT_GOLD));
        JButton logout = Theme.button("Logout", new Color(65,78,105));
        logout.addActionListener(e -> { dispose(); new LoginWindow(); });
        right.add(logout);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    // ── SIDEBAR ────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.BG_PANEL);
        side.setPreferredSize(new Dimension(185, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createMatteBorder(0,0,0,1,Theme.BORDER_COL));

        side.add(Box.createVerticalStrut(18));
        side.add(navSection("📋  NAVIGATION"));
        side.add(navBtn("🏠  Dashboard",     () -> { refreshStats(); showCard("stats"); }));
        side.add(navBtn("📁  All Crimes",    () -> { loadCrimes(crimeDAO.getAllCrimes()); showCard("crimes"); }));
        side.add(navBtn("👥  Manage Users",  () -> { loadUsers(); showCard("users"); }));
        side.add(Box.createVerticalStrut(16));
        side.add(navSection("⚡  ACTIONS"));
        side.add(navBtn("✏️  Update Status", this::updateCrimeStatus));
        side.add(navBtn("🗑️  Delete Crime",  this::deleteCrime));
        side.add(navBtn("🗑️  Delete User",   this::deleteUser));
        side.add(Box.createVerticalGlue());

        // Admin badge at bottom
        JPanel badge = new JPanel();
        badge.setBackground(new Color(35, 25, 15));
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0, Theme.BORDER_COL),
            BorderFactory.createEmptyBorder(10,12,10,12)));
        badge.setLayout(new BoxLayout(badge, BoxLayout.Y_AXIS));
        badge.setMaximumSize(new Dimension(185, 60));
        badge.add(Theme.label("🛡️  ADMINISTRATOR", Theme.FONT_SMALL, Theme.ACCENT_GOLD));
        badge.add(Theme.label("   " + admin.getUsername(), Theme.FONT_SMALL, Theme.TEXT_GRAY));
        side.add(badge);
        return side;
    }

    private JLabel navSection(String text) {
        JLabel l = Theme.label("  " + text, Theme.FONT_SMALL, Theme.TEXT_GRAY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(185, 24));
        l.setBorder(BorderFactory.createEmptyBorder(0,0,2,0));
        return l;
    }

    private JButton navBtn(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(Theme.FONT_BODY);
        b.setForeground(Theme.TEXT_WHITE);
        b.setBackground(Theme.BG_PANEL);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(185, 38));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setBorder(BorderFactory.createEmptyBorder(0,14,0,0));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(Theme.BG_CARD); }
            public void mouseExited (java.awt.event.MouseEvent e) { b.setBackground(Theme.BG_PANEL); }
        });
        b.addActionListener(e -> action.run());
        return b;
    }

    // ── STATS PANEL ────────────────────────────────────────
    private JPanel buildStatsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = Theme.label("📊  System Overview", new Font("Segoe UI", Font.BOLD, 18), Theme.TEXT_WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));
        p.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);

        lblTotal    = new JLabel("0"); styleStatVal(lblTotal, Theme.ACCENT_BLUE);
        lblPending  = new JLabel("0"); styleStatVal(lblPending, Theme.STATUS_PENDING);
        lblResolved = new JLabel("0"); styleStatVal(lblResolved, Theme.STATUS_RESOLVED);
        lblUsers    = new JLabel("0"); styleStatVal(lblUsers, Theme.ACCENT_GREEN);

        grid.add(bigCard("📂", "Total Crimes",    lblTotal,    Theme.ACCENT_BLUE));
        grid.add(bigCard("⏳", "Pending",          lblPending,  Theme.STATUS_PENDING));
        grid.add(bigCard("✅", "Resolved",         lblResolved, Theme.STATUS_RESOLVED));
        grid.add(bigCard("👥", "Registered Users", lblUsers,    Theme.ACCENT_GREEN));

        p.add(grid, BorderLayout.CENTER);

        // Recent activity hint
        JLabel hint = Theme.label("  Use the sidebar to manage crimes and users.", Theme.FONT_SMALL, Theme.TEXT_GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(14,0,0,0));
        p.add(hint, BorderLayout.SOUTH);
        return p;
    }

    private JPanel bigCard(String icon, String title, JLabel valLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10, 6));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        card.add(iconLbl, BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel t = Theme.label(title, Theme.FONT_BODY, Theme.TEXT_GRAY);
        info.add(t);
        info.add(valLabel);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void styleStatVal(JLabel l, Color c) {
        l.setFont(new Font("Segoe UI", Font.BOLD, 32));
        l.setForeground(c);
    }

    // ── CRIME PANEL ────────────────────────────────────────
    private JPanel buildCrimePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Top bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.label("📁  All Crime Records", Theme.FONT_HEAD, Theme.TEXT_WHITE), BorderLayout.WEST);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        searchField = Theme.textField(18);
        JButton srch = Theme.button("🔍 Search", Theme.ACCENT_BLUE);
        JButton clr  = Theme.button("✕", new Color(65,78,105));
        srch.addActionListener(e -> {
            String kw = searchField.getText().trim();
            loadCrimes(kw.isEmpty() ? crimeDAO.getAllCrimes() : crimeDAO.searchCrimes(kw));
        });
        clr.addActionListener(e -> { searchField.setText(""); loadCrimes(crimeDAO.getAllCrimes()); });
        searchBar.add(searchField); searchBar.add(srch); searchBar.add(clr);
        top.add(searchBar, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID","Type","Location","Suspect","Reporter","Contact","Status","Date"};
        crimeModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        crimeTable = new JTable(crimeModel);
        Theme.styleTable(crimeTable);
        int[] widths = {40,110,130,110,110,100,85,130};
        for (int i=0;i<widths.length;i++) crimeTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        crimeTable.getColumn("Status").setCellRenderer(Theme.statusRenderer());

        p.add(Theme.scrollPane(crimeTable), BorderLayout.CENTER);
        return p;
    }

    // ── USERS PANEL ────────────────────────────────────────
    private JPanel buildUsersPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(Theme.label("👥  Registered Users", Theme.FONT_HEAD, Theme.TEXT_WHITE), BorderLayout.NORTH);

        String[] cols = {"ID","Username","Full Name","Email","Phone","Role","Joined"};
        userModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        userTable = new JTable(userModel);
        Theme.styleTable(userTable);

        p.add(Theme.scrollPane(userTable), BorderLayout.CENTER);
        return p;
    }

    // ── DATA LOADERS ───────────────────────────────────────
    private void loadCrimes(List<Crime> crimes) {
        crimeModel.setRowCount(0);
        for (Crime c : crimes)
            crimeModel.addRow(new Object[]{c.getId(), c.getCrimeType(), c.getLocation(),
                c.getSuspectName(), c.getReporterName(), c.getReporterContact(),
                c.getStatus(), c.getReportDate()});
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        for (User u : userDAO.getAllUsers())
            userModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(),
                u.getEmail(), u.getPhone(), u.getRole(), u.getCreatedAt()});
    }

    private void refreshStats() {
        lblTotal.setText(String.valueOf(crimeDAO.countAll()));
        lblPending.setText(String.valueOf(crimeDAO.countByStatus("Pending")));
        lblResolved.setText(String.valueOf(crimeDAO.countByStatus("Resolved")));
        lblUsers.setText(String.valueOf(userDAO.getTotalUsers()));
    }

    private void showCard(String name) { cards.show(contentArea, name); }

    // ── ACTIONS ────────────────────────────────────────────
    private void updateCrimeStatus() {
        showCard("crimes");
        int row = crimeTable.getSelectedRow();
        if (row < 0) { msg("Select a crime record first."); return; }
        int id = (int) crimeModel.getValueAt(row, 0);
        String[] opts = {"Pending", "Investigating", "Resolved", "Closed"};
        String chosen = (String) JOptionPane.showInputDialog(this,
            "Select status for Crime #" + id + ":", "Update Status",
            JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (chosen != null && crimeDAO.updateStatus(id, chosen)) {
            loadCrimes(crimeDAO.getAllCrimes());
            refreshStats();
        }
    }

    private void deleteCrime() {
        showCard("crimes");
        int row = crimeTable.getSelectedRow();
        if (row < 0) { msg("Select a crime record first."); return; }
        int id = (int) crimeModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete crime record #" + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (crimeDAO.deleteCrime(id)) { loadCrimes(crimeDAO.getAllCrimes()); refreshStats(); }
        }
    }

    private void deleteUser() {
        showCard("users");
        int row = userTable.getSelectedRow();
        if (row < 0) { msg("Select a user first."); return; }
        int id = (int) userModel.getValueAt(row, 0);
        String name = (String) userModel.getValueAt(row, 2);
        if (JOptionPane.showConfirmDialog(this, "Delete user \"" + name + "\"?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(id)) { loadUsers(); refreshStats(); }
        }
    }

    private void msg(String m) {
        JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
