package Assignment_Two;

import Assignment_one.CRS;
import Assignment_one.Staff;
import Assignment_one.Trip;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * OrganizeTripDialog - Modal dialog for a CRS Staff member to create and schedule a new trip.
 * Validates all fields including future-date check and positive volunteer count.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class OrganizeTripDialog extends JDialog {

    private final CRS   crs;
    private final Staff staff;

    /**
     * Constructs the OrganizeTripDialog.
     *
     * @param parent the parent JFrame
     * @param crs    the shared CRS controller
     * @param staff  the staff member organising the trip
     */
    public OrganizeTripDialog(JFrame parent, CRS crs, Staff staff) {
        super(parent, "Organize New Trip", true);
        this.crs   = crs;
        this.staff = staff;
        buildUI();
    }

    /**
     * Builds and populates the organize-trip form.
     */
    private void buildUI() {
        setSize(460, 430);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CRSGUI.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 110, 70));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel("Organize New Trip");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel orgLabel = new JLabel("Organizer: " + staff.getFullName());
        orgLabel.setForeground(new Color(180, 230, 200));
        orgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel hText = new JPanel(new GridLayout(2, 1, 0, 2));
        hText.setOpaque(false);
        hText.add(title); hText.add(orgLabel);
        header.add(hText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CRSGUI.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 28, 10, 28));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        JTextField  destinationField  = CRSGUI.styledField(18);
        JTextArea   descArea          = new JTextArea(3, 18);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 200, 220)),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        JScrollPane descScroll = new JScrollPane(descArea);

        String[] crisisOptions = {"FLOOD", "EARTHQUAKE", "WILDFIRE"};
        JComboBox<String> crisisCombo = new JComboBox<>(crisisOptions);
        CRSGUI.styleCombo(crisisCombo);

        JTextField dateField       = CRSGUI.styledField(18);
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
        JTextField volunteersField = CRSGUI.styledField(18);

        CRSGUI.addRow(form, g, 0, "Destination",       destinationField);
        CRSGUI.addRow(form, g, 1, "Description",       descScroll);
        CRSGUI.addRow(form, g, 2, "Crisis Type",       crisisCombo);
        CRSGUI.addRow(form, g, 3, "Trip Date",         dateField);
        CRSGUI.addRow(form, g, 4, "Volunteers Needed", volunteersField);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnRow.setBackground(CRSGUI.BG);
        JButton createBtn = CRSGUI.successButton("Create Trip");
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.setFocusPainted(false);
        btnRow.add(createBtn); btnRow.add(cancelBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        add(root);

        // ── Create action ─────────────────────────────────────────────────────
        createBtn.addActionListener(e -> {
            String dest    = destinationField.getText().trim();
            String desc    = descArea.getText().trim();
            String crisis  = (String) crisisCombo.getSelectedItem();
            String dateStr = dateField.getText().trim();
            String volStr  = volunteersField.getText().trim();

            if (dest.isEmpty() || desc.isEmpty()
                    || dateStr.isEmpty() || dateStr.equals("YYYY-MM-DD") || volStr.isEmpty()) {
                error("All fields are required.");
                return;
            }
            LocalDate tripDate;
            try {
                tripDate = LocalDate.parse(dateStr);
            } catch (DateTimeParseException ex) {
                error("Invalid date. Use format YYYY-MM-DD.");
                return;
            }
            if (!tripDate.isAfter(LocalDate.now())) {
                error("Trip date must be a future date.");
                return;
            }
            int volunteers;
            try {
                volunteers = Integer.parseInt(volStr);
                if (volunteers <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                error("Volunteers required must be a positive whole number.");
                return;
            }

            Trip trip = new Trip(tripDate, dest, desc, crisis, volunteers, staff);
            crs.addTrip(trip);
            staff.organizeTrip(trip);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this,
                "Trip created successfully!\nTrip ID: " + trip.getTripID(), "Success", JOptionPane.INFORMATION_MESSAGE);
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
