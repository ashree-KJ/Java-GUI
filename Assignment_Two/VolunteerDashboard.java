package Assignment_Two;

import Assignment_one.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * VolunteerDashboard - Dashboard JFrame for Volunteers.
 * Provides: profile management (with document upload), apply for trips,
 * and view application status.
 * Includes a JMenuBar with File and Help menus.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class VolunteerDashboard extends JFrame {

    private final CRS       crs;
    private final Volunteer volunteer;
    private final CRSGUI    loginFrame;

    /**
     * Constructs the VolunteerDashboard.
     *
     * @param crs        the shared CRS controller
     * @param volunteer  the logged-in volunteer
     * @param loginFrame reference to login frame (used on logout)
     */
    public VolunteerDashboard(CRS crs, Volunteer volunteer, CRSGUI loginFrame) {
        this.crs        = crs;
        this.volunteer  = volunteer;
        this.loginFrame = loginFrame;
        buildUI();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Main frame
    // ─────────────────────────────────────────────────────────────────────────

    /** Builds the full volunteer dashboard UI. */
    private void buildUI() {
        setTitle("Volunteer Dashboard — " + volunteer.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 630);
        setLocationRelativeTo(null);

        // ── Menu bar ──────────────────────────────────────────────────────────
        JMenuBar mb = new JMenuBar();
        mb.setBackground(new Color(100, 45, 145));
        mb.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JMenu fileMenu = vm("File");
        JMenuItem save  = vi("Save Data", KeyEvent.VK_S);
        JMenuItem out   = vi("Logout",    KeyEvent.VK_L);
        JMenuItem exit  = vi("Exit",      KeyEvent.VK_Q);
        save.addActionListener(e -> doSave());
        out.addActionListener( e -> doLogout());
        exit.addActionListener(e -> { CRSGUI.saveData(crs); System.exit(0); });
        fileMenu.add(save); fileMenu.add(out); fileMenu.addSeparator(); fileMenu.add(exit);

        JMenu profileMenu = vm("Profile");
        JMenuItem uploadDoc = vi("Upload Document", 0);
        uploadDoc.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Use the 'My Profile' tab to upload documents.", "Tip", JOptionPane.INFORMATION_MESSAGE));
        profileMenu.add(uploadDoc);

        JMenu helpMenu = vm("Help");
        JMenuItem about = vi("About", 0);
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "CRS Volunteer Dashboard\n" + volunteer.getFullName(), "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(about);

        mb.add(fileMenu); mb.add(profileMenu); mb.add(helpMenu);
        setJMenuBar(mb);

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(100, 45, 145));
        top.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JLabel lbl = new JLabel("Volunteer Dashboard   |   " + volunteer.getFullName());
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JButton logoutBtn = CRSGUI.dangerButton("Logout");
        logoutBtn.addActionListener(e -> doLogout());
        top.add(lbl, BorderLayout.WEST);
        top.add(logoutBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // ── Tabs ──────────────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("My Profile",        buildProfilePanel());
        tabs.addTab("Available Trips",   buildAvailableTripsPanel());
        tabs.addTab("My Applications",   buildMyApplicationsPanel());
        add(tabs, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────────────────────
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        status.setBackground(new Color(240, 230, 255));
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 180, 230)));
        JButton saveBtn = CRSGUI.successButton("Save Data");
        saveBtn.addActionListener(e -> doSave());
        status.add(new JLabel("Volunteer: " + volunteer.getFullName() + "  |  "));
        status.add(saveBtn);
        add(status, BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — My Profile
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the My Profile tab, including editable profile fields and
     * a document list with upload capability.
     *
     * @return the configured panel
     */
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(CRSGUI.BG);

        // ── Profile fields ────────────────────────────────────────────────────
        JPanel infoCard = new JPanel(new GridBagLayout());
        infoCard.setBackground(CRSGUI.CARD);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 235)),
                BorderFactory.createTitledBorder(" Profile Details ")));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 10, 7, 10);
        g.fill   = GridBagConstraints.HORIZONTAL;

        JTextField nameField    = CRSGUI.styledField(18);
        nameField.setText(volunteer.getFullName());
        JTextField phoneField   = CRSGUI.styledField(18);
        phoneField.setText(volunteer.getPhone());
        JPasswordField passField    = CRSGUI.styledPass(18);
        JPasswordField confirmField = CRSGUI.styledPass(18);

        CRSGUI.addRow(infoCard, g, 0, "Full Name",        nameField);
        CRSGUI.addRow(infoCard, g, 1, "Phone",            phoneField);
        CRSGUI.addRow(infoCard, g, 2, "New Password",     passField);
        CRSGUI.addRow(infoCard, g, 3, "Confirm Password", confirmField);

        JButton updateBtn = CRSGUI.primaryButton("Update Profile");
        g.gridx = 1; g.gridy = 4; g.weightx = 0;
        infoCard.add(updateBtn, g);

        updateBtn.addActionListener(e -> {
            String name  = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String pass  = new String(passField.getPassword());
            String conf  = new String(confirmField.getPassword());

            if (name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and phone cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!pass.isEmpty() && !pass.equals(conf)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            volunteer.setFullName(name);
            volunteer.setPhone(phone);
            if (!pass.isEmpty()) volunteer.setPassword(pass);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this, "Profile updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            setTitle("Volunteer Dashboard — " + volunteer.getFullName());
        });

        panel.add(infoCard, BorderLayout.NORTH);

        // ── Documents ─────────────────────────────────────────────────────────
        JPanel docsCard = new JPanel(new BorderLayout(6, 6));
        docsCard.setBackground(CRSGUI.CARD);
        docsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 235)),
                BorderFactory.createTitledBorder(" My Documents ")));

        DefaultListModel<String> docModel = new DefaultListModel<>();
        refreshDocList(docModel);
        JList<String> docList = new JList<>(docModel);
        docList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        docList.setBackground(CRSGUI.BG);
        docsCard.add(new JScrollPane(docList), BorderLayout.CENTER);

        JPanel docBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        docBtnRow.setBackground(CRSGUI.CARD);
        JButton addDocBtn = CRSGUI.primaryButton("Upload Document");
        addDocBtn.addActionListener(e -> {
            new UploadDocumentDialog(this, crs, volunteer).setVisible(true);
            refreshDocList(docModel);
        });
        docBtnRow.add(addDocBtn);
        docsCard.add(docBtnRow, BorderLayout.SOUTH);

        panel.add(docsCard, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Refreshes the document JList model.
     *
     * @param model the list model to update
     */
    private void refreshDocList(DefaultListModel<String> model) {
        model.clear();
        if (volunteer.getDocuments().isEmpty()) {
            model.addElement("(No documents uploaded yet)");
        } else {
            for (Document doc : volunteer.getDocuments()) {
                model.addElement(doc.toString());
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — Available Trips
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the Available Trips tab, allowing volunteers to apply for trips.
     *
     * @return the configured panel
     */
    private JPanel buildAvailableTripsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        String[] cols = {"Trip ID", "Destination", "Crisis Type", "Date", "Description", "Slots Left"};
        JTable table = CRSGUI.styledTable(cols);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        refreshAvailableTrips(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Detail area below table
        JTextArea detail = new JTextArea(3, 30);
        detail.setEditable(false);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setBackground(CRSGUI.ACCENT);
        detail.setBorder(BorderFactory.createTitledBorder("Trip Details"));
        table.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                ArrayList<Trip> avail = crs.getAvailableTrips();
                if (row < avail.size()) {
                    Trip t = avail.get(row);
                    detail.setText(
                        "Destination : " + t.getDestination() + "\n" +
                        "Description : " + t.getDescription() + "\n" +
                        "Organizer   : " + t.getOrganizer().getFullName() +
                        "   |   Date: " + t.getTripDate()
                    );
                }
            }
        });
        panel.add(new JScrollPane(detail), BorderLayout.SOUTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setBackground(CRSGUI.BG);
        JButton applyBtn   = CRSGUI.primaryButton("Apply for Trip");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setFocusPainted(false);

        applyBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a trip first.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            ArrayList<Trip> avail = crs.getAvailableTrips();
            Trip selected = avail.get(row);

            if (crs.hasApplied(volunteer, selected)) {
                JOptionPane.showMessageDialog(this, "You have already applied for this trip.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (crs.hasDateConflict(volunteer, selected)) {
                JOptionPane.showMessageDialog(this, "You have an accepted trip on the same date.", "Date Conflict", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                "Apply for trip to " + selected.getDestination() + " on " + selected.getTripDate() + "?",
                "Confirm Application", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            Application app = new Application(volunteer, selected);
            volunteer.applyForTrip(app);
            selected.addApplication(app);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this, "Application submitted! App ID: " + app.getApplicationID(), "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAvailableTrips(model);
        });

        refreshBtn.addActionListener(e -> refreshAvailableTrips(model));

        btnRow.add(applyBtn); btnRow.add(refreshBtn);

        // Wrap buttons + detail into south
        JPanel southWrap = new JPanel(new BorderLayout(4, 4));
        southWrap.setBackground(CRSGUI.BG);
        southWrap.add(btnRow, BorderLayout.NORTH);
        panel.add(southWrap, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Refreshes the available trips table.
     *
     * @param model the table model to update
     */
    private void refreshAvailableTrips(DefaultTableModel model) {
        model.setRowCount(0);
        for (Trip t : crs.getAvailableTrips()) {
            int slots = t.getVolunteersRequired() - t.getAcceptedCount();
            model.addRow(new Object[]{
                t.getTripID(), t.getDestination(), t.getCrisisType(),
                t.getTripDate(), t.getDescription(), slots + " left"
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — My Applications (View Application Status)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the My Applications tab so volunteers can view their application status.
     *
     * @return the configured panel
     */
    private JPanel buildMyApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        String[] cols = {"App ID", "Trip ID", "Destination", "Trip Date", "Applied Date", "Status", "Remarks"};
        JTable table = CRSGUI.styledTable(cols);
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        // Colour-code the Status column
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (col == 5 && val != null) {
                    switch (val.toString()) {
                        case "ACCEPTED": c.setForeground(new Color(0, 140, 60)); break;
                        case "REJECTED": c.setForeground(new Color(190, 30, 30)); break;
                        default:         c.setForeground(new Color(180, 120, 0)); break;
                    }
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(CRSGUI.TEXT_DARK);
                }
                return c;
            }
        });

        refreshMyApplications(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setBackground(CRSGUI.BG);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> refreshMyApplications(model));
        JLabel hint = new JLabel("  Status is colour-coded: green = accepted, red = rejected, orange = pending");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(CRSGUI.TEXT_MID);
        btnRow.add(refreshBtn); btnRow.add(hint);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Refreshes the My Applications table.
     *
     * @param model the table model to update
     */
    private void refreshMyApplications(DefaultTableModel model) {
        model.setRowCount(0);
        for (Application app : volunteer.getApplications()) {
            Trip t = app.getTrip();
            model.addRow(new Object[]{
                app.getApplicationID(), t.getTripID(), t.getDestination(),
                t.getTripDate(), app.getApplicationDate(), app.getStatus(), app.getRemarks()
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Actions
    // ─────────────────────────────────────────────────────────────────────────

    /** Saves data and shows confirmation. */
    private void doSave() {
        CRSGUI.saveData(crs);
        JOptionPane.showMessageDialog(this, "Data saved.", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Saves, disposes, and returns to login. */
    private void doLogout() {
        CRSGUI.saveData(crs);
        dispose();
        loginFrame.showLogin();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Menu helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static JMenu vm(String t) {
        JMenu m = new JMenu(t);
        m.setForeground(Color.WHITE);
        m.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return m;
    }

    private static JMenuItem vi(String t, int key) {
        JMenuItem item = new JMenuItem(t);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (key != 0) item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        return item;
    }
}
