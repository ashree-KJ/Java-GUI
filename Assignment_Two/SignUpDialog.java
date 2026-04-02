package Assignment_Two;

import Assignment_one.CRS;
import Assignment_one.Volunteer;

import javax.swing.*;
import java.awt.*;

/**
 * SignUpDialog - Modal dialog allowing new users to register as Volunteers.
 * Validates all fields before creating the account and persisting data.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class SignUpDialog extends JDialog {

    private final CRS crs;

    /**
     * Constructs the SignUpDialog.
     *
     * @param parent the parent JFrame
     * @param crs    the shared CRS controller
     */
    public SignUpDialog(JFrame parent, CRS crs) {
        super(parent, "Sign Up as Volunteer", true);
        this.crs = crs;
        buildUI();
    }

    /**
     * Builds and populates the sign-up form.
     */
    private void buildUI() {
        setSize(420, 350);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CRSGUI.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(100, 45, 145));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel("Create Volunteer Account");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CRSGUI.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 28, 10, 28));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        JTextField   usernameField = CRSGUI.styledField(18);
        JPasswordField passwordField = CRSGUI.styledPass(18);
        JPasswordField confirmField  = CRSGUI.styledPass(18);
        JTextField   nameField     = CRSGUI.styledField(18);
        JTextField   phoneField    = CRSGUI.styledField(18);

        CRSGUI.addRow(form, g, 0, "Username",         usernameField);
        CRSGUI.addRow(form, g, 1, "Password",         passwordField);
        CRSGUI.addRow(form, g, 2, "Confirm Password", confirmField);
        CRSGUI.addRow(form, g, 3, "Full Name",        nameField);
        CRSGUI.addRow(form, g, 4, "Phone",            phoneField);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnRow.setBackground(CRSGUI.BG);
        JButton registerBtn = CRSGUI.primaryButton("Register");
        JButton cancelBtn   = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.setFocusPainted(false);
        btnRow.add(registerBtn); btnRow.add(cancelBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        add(root);

        // ── Register action ───────────────────────────────────────────────────
        registerBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirm  = new String(confirmField.getPassword());
            String name     = nameField.getText().trim();
            String phone    = phoneField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || name.isEmpty() || phone.isEmpty()) {
                error("All fields are required.");
                return;
            }
            if (password.length() < 4) {
                error("Password must be at least 4 characters.");
                return;
            }
            if (!password.equals(confirm)) {
                error("Passwords do not match.");
                return;
            }
            if (crs.usernameExists(username)) {
                error("Username already taken. Please choose another.");
                return;
            }

            Volunteer v = new Volunteer(username, password, name, phone);
            crs.addUser(v);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this, "Registration successful! You may now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());
    }

    /**
     * Shows a validation error dialog.
     *
     * @param msg the error message to display
     */
    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
