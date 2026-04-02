package Assignment_Two;

import Assignment_one.CRS;
import Assignment_one.Staff;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * RecordStaffDialog - Modal dialog for a CRS Manager to record a new staff member.
 * Validates all fields including date format and duplicate username checks.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class RecordStaffDialog extends JDialog {

    private final CRS   crs;
    private final Staff manager;

    /**
     * Constructs the RecordStaffDialog.
     *
     * @param parent  the parent JFrame
     * @param crs     the shared CRS controller
     * @param manager the currently logged-in manager
     */
    public RecordStaffDialog(JFrame parent, CRS crs, Staff manager) {
        super(parent, "Record New Staff Member", true);
        this.crs     = crs;
        this.manager = manager;
        buildUI();
    }

    /**
     * Builds and populates the record-staff form.
     */
    private void buildUI() {
        setSize(440, 420);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CRSGUI.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CRSGUI.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel("Record New Staff Member");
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

        JTextField    usernameField  = CRSGUI.styledField(18);
        JPasswordField passField     = CRSGUI.styledPass(18);
        JTextField    nameField      = CRSGUI.styledField(18);
        JTextField    phoneField     = CRSGUI.styledField(18);
        JTextField    positionField  = CRSGUI.styledField(18);
        JTextField    dateField      = CRSGUI.styledField(18);
        dateField.setText("YYYY-MM-DD");
        dateField.setForeground(Color.GRAY);
        dateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (dateField.getText().equals("YYYY-MM-DD")) {
                    dateField.setText("");
                    dateField.setForeground(CRSGUI.TEXT_DARK);
                }
            }
        });

        CRSGUI.addRow(form, g, 0, "Username",    usernameField);
        CRSGUI.addRow(form, g, 1, "Password",    passField);
        CRSGUI.addRow(form, g, 2, "Full Name",   nameField);
        CRSGUI.addRow(form, g, 3, "Phone",       phoneField);
        CRSGUI.addRow(form, g, 4, "Position",    positionField);
        CRSGUI.addRow(form, g, 5, "Date Joined", dateField);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnRow.setBackground(CRSGUI.BG);
        JButton saveBtn   = CRSGUI.primaryButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.setFocusPainted(false);
        btnRow.add(saveBtn); btnRow.add(cancelBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        add(root);

        // ── Save action ───────────────────────────────────────────────────────
        saveBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passField.getPassword());
            String name     = nameField.getText().trim();
            String phone    = phoneField.getText().trim();
            String position = positionField.getText().trim();
            String dateStr  = dateField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || name.isEmpty()
                    || phone.isEmpty() || position.isEmpty()
                    || dateStr.isEmpty() || dateStr.equals("YYYY-MM-DD")) {
                error("All fields are required.");
                return;
            }
            if (crs.usernameExists(username)) {
                error("Username already exists. Choose a different one.");
                return;
            }
            LocalDate dateJoined;
            try {
                dateJoined = LocalDate.parse(dateStr);
            } catch (DateTimeParseException ex) {
                error("Invalid date format. Please use YYYY-MM-DD.");
                return;
            }

            Staff staff = new Staff(username, password, name, phone, position, dateJoined);
            crs.addUser(staff);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this, "Staff member recorded: " + name, "Success", JOptionPane.INFORMATION_MESSAGE);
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
