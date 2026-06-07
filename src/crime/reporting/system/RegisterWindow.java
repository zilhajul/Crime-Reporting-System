package crime.reporting.system;

import javax.swing.*;
import java.awt.*;

public class RegisterWindow extends JDialog {

    private JTextField tfUser, tfName, tfEmail, tfPhone;
    private JPasswordField tfPass, tfConfirm;
    private UserDAO dao = new UserDAO();

    public RegisterWindow(JFrame parent) {
        super(parent, "Create New Account", true);
        setSize(430, 540);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(),   BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,2,0,Theme.ACCENT_BLUE),
            BorderFactory.createEmptyBorder(12,0,12,0)));
        JLabel lbl = Theme.label("👤  Create Your Account", Theme.FONT_TITLE, Theme.TEXT_WHITE);
        p.add(lbl);
        return p;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_DARK);
        form.setBorder(BorderFactory.createEmptyBorder(20, 35, 10, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 0, 2, 0);

        tfUser    = Theme.textField(18);
        tfName    = Theme.textField(18);
        tfEmail   = Theme.textField(18);
        tfPhone   = Theme.textField(18);
        tfPass    = Theme.passwordField(18);
        tfConfirm = Theme.passwordField(18);

        Object[][] rows = {
            {"Full Name *",       tfName},
            {"Username *",        tfUser},
            {"Email",             tfEmail},
            {"Phone",             tfPhone},
            {"Password *",        tfPass},
            {"Confirm Password *",tfConfirm},
        };

        int row = 0;
        for (Object[] r : rows) {
            gbc.gridy = row++;
            form.add(Theme.label((String)r[0], Theme.FONT_BOLD, Theme.TEXT_GRAY), gbc);
            gbc.gridy = row++;
            form.add((JComponent)r[1], gbc);
        }
        return form;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER_COL));

        JButton cancel = Theme.button("Cancel", new Color(65,78,105));
        cancel.addActionListener(e -> dispose());

        JButton register = Theme.button("✅  Register", Theme.ACCENT_BLUE);
        register.addActionListener(e -> doRegister());

        p.add(cancel);
        p.add(register);
        return p;
    }

    private void doRegister() {
        String name  = tfName.getText().trim();
        String user  = tfUser.getText().trim();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();
        String pass  = new String(tfPass.getPassword()).trim();
        String conf  = new String(tfConfirm.getPassword()).trim();

        if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required (*) fields.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(conf)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (pass.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dao.register(user, pass, name, email, phone)) {
            JOptionPane.showMessageDialog(this, "✅ Account created! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Username already taken. Try another.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
