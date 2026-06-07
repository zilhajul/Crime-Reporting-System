package crime.reporting.system;

import crime.reporting.system.LoginWindow;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class UserDashboard extends JFrame {

    private User user;
    private CrimeDAO crimeDAO = new CrimeDAO();

    private JPanel contentArea;
    private CardLayout cards = new CardLayout();

    private JTable myTable;
    private DefaultTableModel myModel;

    private JLabel lblMine, lblPending, lblResolved;

    public UserDashboard(User user) {
        this.user = user;
        setTitle("User Dashboard — " + user.getFullName());
        setSize(1000, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_DARK);

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(cards);
        contentArea.setBackground(Theme.BG_DARK);
        contentArea.add(buildHomePanel(),    "home");
        contentArea.add(buildMyReports(),    "myreports");
        contentArea.add(buildReportForm(),   "report");
        add(contentArea, BorderLayout.CENTER);

        refreshStats();
        loadMyReports();
        showCard("home");
        setVisible(true);
    }

    // ── HEADER ─────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Theme.BG_PANEL);
        h.setPreferredSize(new Dimension(0, 60));
        h.setBorder(BorderFactory.createMatteBorder(0,0,2,0,Theme.ACCENT_BLUE));

        JLabel logo = Theme.label("  🚨  Crime Reporting System", Theme.FONT_TITLE, Theme.TEXT_WHITE);
        h.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        right.setOpaque(false);
        right.add(Theme.label("👤  " + user.getFullName(), Theme.FONT_BOLD, Theme.ACCENT_GREEN));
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
        side.add(navSection("📋  MENU"));
        side.add(navBtn("🏠  My Dashboard",    () -> { refreshStats(); showCard("home"); }));
        side.add(navBtn("🚨  Report a Crime",  () -> showCard("report")));
        side.add(navBtn("📂  My Reports",      () -> { loadMyReports(); showCard("myreports"); }));
        side.add(Box.createVerticalGlue());

        // User badge
        JPanel badge = new JPanel();
        badge.setBackground(new Color(15, 30, 20));
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0, Theme.BORDER_COL),
            BorderFactory.createEmptyBorder(10,12,10,12)));
        badge.setLayout(new BoxLayout(badge, BoxLayout.Y_AXIS));
        badge.setMaximumSize(new Dimension(185, 60));
        badge.add(Theme.label("👤  CITIZEN USER", Theme.FONT_SMALL, Theme.ACCENT_GREEN));
        badge.add(Theme.label("   " + user.getUsername(), Theme.FONT_SMALL, Theme.TEXT_GRAY));
        side.add(badge);
        return side;
    }

    private JLabel navSection(String text) {
        JLabel l = Theme.label("  " + text, Theme.FONT_SMALL, Theme.TEXT_GRAY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(185, 24));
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

    // ── HOME / STATS PANEL ─────────────────────────────────
    private JPanel buildHomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel welcome = Theme.label("👋  Welcome, " + user.getFullName() + "!", new Font("Segoe UI", Font.BOLD, 20), Theme.TEXT_WHITE);
        welcome.setBorder(BorderFactory.createEmptyBorder(0,0,18,0));
        p.add(welcome, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 3, 14, 0));
        grid.setOpaque(false);

        lblMine     = new JLabel("0"); styleStatVal(lblMine, Theme.ACCENT_BLUE);
        lblPending  = new JLabel("0"); styleStatVal(lblPending, Theme.STATUS_PENDING);
        lblResolved = new JLabel("0"); styleStatVal(lblResolved, Theme.STATUS_RESOLVED);

        grid.add(bigCard("📂", "My Reports",  lblMine,     Theme.ACCENT_BLUE));
        grid.add(bigCard("⏳", "Pending",      lblPending,  Theme.STATUS_PENDING));
        grid.add(bigCard("✅", "Resolved",     lblResolved, Theme.STATUS_RESOLVED));
        p.add(grid, BorderLayout.CENTER);

        // Info tip
        JPanel tip = new JPanel();
        tip.setBackground(Theme.BG_CARD);
        tip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,3,0,0,Theme.ACCENT_BLUE),
            BorderFactory.createEmptyBorder(12,14,12,14)));
        tip.setLayout(new BoxLayout(tip, BoxLayout.Y_AXIS));
        tip.add(Theme.label("ℹ️  How to use:", Theme.FONT_BOLD, Theme.TEXT_WHITE));
        tip.add(Box.createVerticalStrut(5));
        tip.add(Theme.label("  • Click 'Report a Crime' to submit a new crime report.", Theme.FONT_BODY, Theme.TEXT_GRAY));
        tip.add(Theme.label("  • Click 'My Reports' to track the status of your submissions.", Theme.FONT_BODY, Theme.TEXT_GRAY));
        tip.add(Theme.label("  • Status is updated by the admin (Pending → Investigating → Resolved).", Theme.FONT_BODY, Theme.TEXT_GRAY));
        JPanel tipWrap = new JPanel(new BorderLayout());
        tipWrap.setOpaque(false);
        tipWrap.setBorder(BorderFactory.createEmptyBorder(18,0,0,0));
        tipWrap.add(tip);
        p.add(tipWrap, BorderLayout.SOUTH);
        return p;
    }

    private JPanel bigCard(String icon, String title, JLabel val, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10,5));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,3,0,0,accent),
            BorderFactory.createEmptyBorder(16,16,16,16)));
        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        card.add(ico, BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Theme.label(title, Theme.FONT_BODY, Theme.TEXT_GRAY));
        info.add(val);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void styleStatVal(JLabel l, Color c) {
        l.setFont(new Font("Segoe UI", Font.BOLD, 30));
        l.setForeground(c);
    }

    // ── MY REPORTS TABLE ───────────────────────────────────
    private JPanel buildMyReports() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        p.add(Theme.label("📂  My Crime Reports", Theme.FONT_HEAD, Theme.TEXT_WHITE), BorderLayout.NORTH);

        String[] cols = {"ID","Type","Location","Suspect","Status","Date"};
        myModel = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
        myTable = new JTable(myModel);
        Theme.styleTable(myTable);
        myTable.getColumn("Status").setCellRenderer(Theme.statusRenderer());
        int[] w = {45,120,160,130,90,160};
        for (int i=0;i<w.length;i++) myTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        p.add(Theme.scrollPane(myTable), BorderLayout.CENTER);
        return p;
    }

    // ── REPORT FORM ────────────────────────────────────────
    private JTextField rfType, rfLocation, rfSuspect, rfContact;
    private JTextArea  rfDesc;

    private JPanel buildReportForm() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Theme.BG_DARK);
        outer.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel title = Theme.label("🚨  Submit a Crime Report", new Font("Segoe UI",Font.BOLD,18), Theme.TEXT_WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));
        outer.add(title, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COL,1),
            BorderFactory.createEmptyBorder(20,25,20,25)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,4,6,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] types = {"Theft","Robbery","Assault","Murder","Fraud","Kidnapping","Vandalism","Drug Offense","Cybercrime","Other"};
        JComboBox<String> cbType = Theme.comboBox(types);
        rfType     = Theme.textField(24);
        rfLocation = Theme.textField(24);
        rfSuspect  = Theme.textField(24);
        rfContact  = Theme.textField(24);
        rfDesc     = Theme.textArea(4, 24);
        rfContact.setText(user.getPhone() != null ? user.getPhone() : "");

        cbType.addActionListener(e -> rfType.setText((String)cbType.getSelectedItem()));
        rfType.setText((String)cbType.getSelectedItem());

        Object[][] rows = {
            {"Crime Type *", cbType},
            {"Location *",   rfLocation},
            {"Suspect Name", rfSuspect},
            {"Your Contact *", rfContact},
        };

        int row = 0;
        for (Object[] r : rows) {
            gbc.gridx=0; gbc.gridy=row; gbc.weightx=0;
            form.add(Theme.label((String)r[0], Theme.FONT_BOLD, Theme.TEXT_GRAY), gbc);
            gbc.gridx=1; gbc.weightx=1;
            form.add((JComponent)r[1], gbc);
            row++;
        }
        gbc.gridx=0; gbc.gridy=row; gbc.weightx=0;
        form.add(Theme.label("Description", Theme.FONT_BOLD, Theme.TEXT_GRAY), gbc);
        gbc.gridx=1; gbc.weightx=1;
        form.add(new JScrollPane(rfDesc) {{
            setBorder(BorderFactory.createEmptyBorder());
        }}, gbc);

        outer.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        btns.setOpaque(false);
        JButton reset  = Theme.button("Reset",       new Color(65,78,105));
        JButton submit = Theme.button("🚨  Submit Report", Theme.ACCENT_RED);
        reset.addActionListener(e -> resetForm());
        submit.addActionListener(e -> submitReport());
        btns.add(reset); btns.add(submit);
        outer.add(btns, BorderLayout.SOUTH);
        return outer;
    }

    private void resetForm() {
        rfType.setText("Theft");
        rfLocation.setText("");
        rfSuspect.setText("");
        rfDesc.setText("");
    }

    private void submitReport() {
        String type     = rfType.getText().trim();
        String location = rfLocation.getText().trim();
        String contact  = rfContact.getText().trim();
        if (type.isEmpty() || location.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all required (*) fields.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Crime c = new Crime(0, type, location, rfDesc.getText().trim(),
            rfSuspect.getText().trim(), user.getFullName(), contact,
            user.getId(), "Pending", null);
        if (crimeDAO.addCrime(c)) {
            JOptionPane.showMessageDialog(this, "✅ Report submitted! We will investigate shortly.", "Success", JOptionPane.INFORMATION_MESSAGE);
            resetForm();
            loadMyReports();
            refreshStats();
            showCard("myreports");
        } else {
            JOptionPane.showMessageDialog(this, "❌ Submission failed. Check DB connection.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── HELPERS ────────────────────────────────────────────
    private void loadMyReports() {
        if (myModel == null) return;
        myModel.setRowCount(0);
        for (Crime c : crimeDAO.getCrimesByUser(user.getId()))
            myModel.addRow(new Object[]{c.getId(), c.getCrimeType(), c.getLocation(),
                c.getSuspectName(), c.getStatus(), c.getReportDate()});
    }

    private void refreshStats() {
        List<Crime> mine = crimeDAO.getCrimesByUser(user.getId());
        if (lblMine == null) return;
        lblMine.setText(String.valueOf(mine.size()));
        lblPending.setText(String.valueOf(mine.stream().filter(c->"Pending".equals(c.getStatus())).count()));
        lblResolved.setText(String.valueOf(mine.stream().filter(c->"Resolved".equals(c.getStatus())).count()));
    }

    private void showCard(String name) { cards.show(contentArea, name); }
}
