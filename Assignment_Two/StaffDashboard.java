package Assignment_Two;

import Assignment_one.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * StaffDashboard - Dashboard JFrame for CRS Staff members.
 * Provides: organize trips, manage volunteer applications, view all trips.
 * Includes a JMenuBar with File, Trips and Help menus.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class StaffDashboard extends JFrame {

    private final CRS    crs;
    private final Staff  staff;
    private final CRSGUI loginFrame;

    private DefaultTableModel myTripsModel;
    private DefaultTableModel allTripsModel;

    /**
     * Constructs the StaffDashboard.
     *
     * @param crs        the shared CRS controller
     * @param staff      the logged-in staff member
     * @param loginFrame reference to login frame (used on logout)
     */
    public StaffDashboard(CRS crs, Staff staff, CRSGUI loginFrame) {
        this.crs        = crs;
        this.staff      = staff;
        this.loginFrame = loginFrame;
        buildUI();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Main frame
    // ─────────────────────────────────────────────────────────────────────────

    /** Builds the full staff dashboard UI. */
    private void buildUI() {
        setTitle("Staff Dashboard — " + staff.getFullName() + " (" + staff.getPosition() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 630);
        setLocationRelativeTo(null);

        // ── Menu bar ──────────────────────────────────────────────────────────
        JMenuBar mb = new JMenuBar();
        mb.setBackground(new Color(0, 110, 70));
        mb.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JMenu fileMenu  = sm("File");
        JMenuItem save  = si("Save Data", KeyEvent.VK_S);
        JMenuItem out   = si("Logout",    KeyEvent.VK_L);
        JMenuItem exit  = si("Exit",      KeyEvent.VK_Q);
        save.addActionListener(e -> doSave());
        out.addActionListener( e -> doLogout());
        exit.addActionListener(e -> { CRSGUI.saveData(crs); System.exit(0); });
        fileMenu.add(save); fileMenu.add(out); fileMenu.addSeparator(); fileMenu.add(exit);

        JMenu tripsMenu = sm("Trips");
        JMenuItem newTrip = si("Organize New Trip", 0);
        newTrip.addActionListener(e -> openOrganizeTrip());
        tripsMenu.add(newTrip);

        JMenu helpMenu = sm("Help");
        JMenuItem about = si("About", 0);
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "CRS Staff Dashboard\nLogged in as: " + staff.getFullName(), "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(about);

        mb.add(fileMenu); mb.add(tripsMenu); mb.add(helpMenu);
        setJMenuBar(mb);

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(0, 110, 70));
        top.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JLabel lbl = new JLabel("Staff Dashboard   |   " + staff.getFullName() + "   [" + staff.getPosition() + "]");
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
        tabs.addTab("My Trips",            buildMyTripsPanel());
        tabs.addTab("Manage Applications", buildManageApplicationsPanel());
        tabs.addTab("All Trips",           buildAllTripsPanel());
        add(tabs, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────────────────────
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        status.setBackground(new Color(220, 240, 230));
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(180, 210, 190)));
        JButton saveBtn = CRSGUI.successButton("Save Data");
        saveBtn.addActionListener(e -> doSave());
        status.add(new JLabel("Staff: " + staff.getFullName() + "  |  "));
        status.add(saveBtn);
        add(status, BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — My Trips
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the My Trips tab.
     *
     * @return the configured panel
     */
    private JPanel buildMyTripsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        String[] cols = {"Trip ID", "Destination", "Crisis Type", "Date", "Required", "Accepted"};
        JTable table = CRSGUI.styledTable(cols);
        myTripsModel = (DefaultTableModel) table.getModel();
        refreshMyTrips();
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(CRSGUI.BG);
        JButton organizeBtn = CRSGUI.successButton("+ Organize New Trip");
        organizeBtn.addActionListener(e -> openOrganizeTrip());
        JButton refreshBtn  = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> refreshMyTrips());
        btnRow.add(organizeBtn); btnRow.add(refreshBtn);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Refreshes the My Trips table with trips organised by the current staff member.
     */
    public void refreshMyTrips() {
        myTripsModel.setRowCount(0);
        for (Trip t : crs.getTripsByOrganizer(staff)) {
            myTripsModel.addRow(new Object[]{
                t.getTripID(), t.getDestination(), t.getCrisisType(),
                t.getTripDate(), t.getVolunteersRequired(), t.getAcceptedCount()
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — Manage Applications
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the Manage Applications tab.
     *
     * @return the configured panel
     */
    private JPanel buildManageApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        // Trip selector
        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        selectorRow.setBackground(CRSGUI.ACCENT);
        selectorRow.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 210, 235)));
        JLabel selLbl = new JLabel("Select Trip:");
        selLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JComboBox<Trip> tripCombo = new JComboBox<>();
        CRSGUI.styleCombo(tripCombo);
        tripCombo.setPreferredSize(new Dimension(280, 28));
        refreshTripCombo(tripCombo);
        selectorRow.add(selLbl); selectorRow.add(tripCombo);
        panel.add(selectorRow, BorderLayout.NORTH);

        // Applications table
        String[] cols = {"App ID", "Volunteer", "Phone", "Applied Date", "Status", "Documents"};
        JTable appTable = CRSGUI.styledTable(cols);
        DefaultTableModel appModel = (DefaultTableModel) appTable.getModel();
        panel.add(new JScrollPane(appTable), BorderLayout.CENTER);

        // Status bar per trip
        JLabel tripInfo = new JLabel("   Select a trip to view applications.");
        tripInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        tripInfo.setForeground(CRSGUI.TEXT_MID);

        // Load on selection
        tripCombo.addActionListener(e -> {
            Trip sel = (Trip) tripCombo.getSelectedItem();
            if (sel == null) return;
            refreshAppTable(appModel, sel);
            tripInfo.setText("  Trip: " + sel.getDestination() + "  |  Applications: " + sel.getApplications().size());
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setBackground(CRSGUI.BG);
        JButton reviewBtn  = CRSGUI.primaryButton("Review Application");
        JButton refreshTripsBtn = new JButton("Refresh Trips");
        refreshTripsBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshTripsBtn.setFocusPainted(false);

        reviewBtn.addActionListener(e -> {
            int row = appTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an application first.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Trip sel = (Trip) tripCombo.getSelectedItem();
            if (sel == null) return;
            Application app = sel.getApplications().get(row);
            new ReviewApplicationDialog(this, crs, app).setVisible(true);
            refreshAppTable(appModel, sel);
        });

        refreshTripsBtn.addActionListener(e -> refreshTripCombo(tripCombo));

        btnRow.add(reviewBtn); btnRow.add(refreshTripsBtn); btnRow.add(tripInfo);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Refreshes the trip combo box with trips organised by this staff member.
     *
     * @param combo the JComboBox to refresh
     */
    private void refreshTripCombo(JComboBox<Trip> combo) {
        combo.removeAllItems();
        for (Trip t : crs.getTripsByOrganizer(staff)) combo.addItem(t);
    }

    /**
     * Populates the applications table for the given trip.
     *
     * @param model the table model to update
     * @param trip  the selected trip
     */
    private void refreshAppTable(DefaultTableModel model, Trip trip) {
        model.setRowCount(0);
        for (Application app : trip.getApplications()) {
            Volunteer v = app.getVolunteer();
            model.addRow(new Object[]{
                app.getApplicationID(), v.getFullName(), v.getPhone(),
                app.getApplicationDate(), app.getStatus(), v.getDocuments().size() + " doc(s)"
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — All Trips
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the All Trips tab (View ALL requirement).
     *
     * @return the configured panel
     */
    private JPanel buildAllTripsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        String[] cols = {"Trip ID", "Destination", "Crisis Type", "Date", "Organizer", "Slots"};
        JTable table = CRSGUI.styledTable(cols);
        allTripsModel = (DefaultTableModel) table.getModel();
        populateAllTrips();
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setBackground(CRSGUI.BG);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> populateAllTrips());
        btnRow.add(refreshBtn);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    /** Fills the All Trips table. */
    private void populateAllTrips() {
        allTripsModel.setRowCount(0);
        for (Trip t : crs.getTrips()) {
            allTripsModel.addRow(new Object[]{
                t.getTripID(), t.getDestination(), t.getCrisisType(),
                t.getTripDate(), t.getOrganizer().getFullName(),
                t.getAcceptedCount() + " / " + t.getVolunteersRequired()
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Actions
    // ─────────────────────────────────────────────────────────────────────────

    /** Opens the Organize Trip dialog and refreshes tables. */
    private void openOrganizeTrip() {
        new OrganizeTripDialog(this, crs, staff).setVisible(true);
        refreshMyTrips();
        populateAllTrips();
    }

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

    private static JMenu sm(String t) {
        JMenu m = new JMenu(t);
        m.setForeground(Color.WHITE);
        m.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return m;
    }

    private static JMenuItem si(String t, int key) {
        JMenuItem item = new JMenuItem(t);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (key != 0) item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        return item;
    }
}
