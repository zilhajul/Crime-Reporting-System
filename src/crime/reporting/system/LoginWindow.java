package crime.reporting.system;

import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame {

    private JTextField    tfUsername;
    private JPasswordField tfPassword;
    private UserDAO userDAO = new UserDAO();

    public LoginWindow() {
        setTitle("Crime Reporting System — Login");
        setSize(420, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildBanner(), BorderLayout.NORTH);
        add(buildForm(),   BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel buildBanner() {
        JPanel p = new JPanel();
        p.setBackground(Theme.BG_PANEL);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,3,0, Theme.ACCENT_RED),
            BorderFactory.createEmptyBorder(25, 20, 20, 20)));

        JLabel icon = Theme.label("🚨", new Font("Segoe UI Emoji", Font.PLAIN, 40), Color.WHITE);
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = Theme.label("Crime Reporting System", Theme.FONT_TITLE, Theme.TEXT_WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = Theme.label("Secure Law Enforcement Portal", Theme.FONT_SMALL, Theme.TEXT_GRAY);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        p.add(icon);
        p.add(Box.createVerticalStrut(6));
        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        return p;
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BG_DARK);
        outer.setBorder(BorderFactory.createEmptyBorder(25, 40, 10, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridwidth = 1;
        gbc.weightx = 1;

        tfUsername = Theme.textField(20);
        tfPassword = Theme.passwordField(20);
        tfUsername.setToolTipText("Enter your username");
        tfPassword.setToolTipText("Enter your password");

        // Labels
        gbc.gridy = 0;
        outer.add(Theme.label("Username", Theme.FONT_BOLD, Theme.TEXT_GRAY), gbc);
        gbc.gridy = 1;
        outer.add(tfUsername, gbc);
        gbc.gridy = 2;
        outer.add(Box.createVerticalStrut(4), gbc);
        gbc.gridy = 3;
        outer.add(Theme.label("Password", Theme.FONT_BOLD, Theme.TEXT_GRAY), gbc);
        gbc.gridy = 4;
        outer.add(tfPassword, gbc);
        gbc.gridy = 5;
        outer.add(Box.createVerticalStrut(8), gbc);

        JButton loginBtn = Theme.button("  🔐  Sign In  ", Theme.ACCENT_RED);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(0, 42));
        loginBtn.addActionListener(e -> doLogin());
        gbc.gridy = 6;
        outer.add(loginBtn, gbc);

        // Enter key on password
        tfPassword.addActionListener(e -> doLogin());

        // Divider
        gbc.gridy = 7;
        outer.add(divider(), gbc);

        // Register link
        JButton regBtn = Theme.button("  👤  New User? Register  ", new Color(38, 55, 90));
        regBtn.addActionListener(e -> new RegisterWindow(this));
        gbc.gridy = 8;
        outer.add(regBtn, gbc);

        return outer;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER_COL);
        sep.setBackground(Theme.BG_DARK);
        return sep;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER_COL));
        JLabel hint = Theme.label("Default Admin → username: admin  |  password: admin123", Theme.FONT_SMALL, Theme.TEXT_GRAY);
        p.add(hint);
        return p;
    }

    private void doLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(tfPassword.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            showErr("Please enter username and password.");
            return;
        }
        User u = userDAO.login(user, pass);
        if (u == null) {
            showErr("Invalid username or password.");
            tfPassword.setText("");
            return;
        }
        dispose();
        if ("admin".equals(u.getRole())) new AdminDashboard(u);
        else                              new UserDashboard(u);
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Login Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        DBConnection.createTables();
        SwingUtilities.invokeLater(LoginWindow::new);
    }
}
