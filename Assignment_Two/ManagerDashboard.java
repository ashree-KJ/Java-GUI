package Assignment_Two;

import Assignment_one.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * ManagerDashboard - Dashboard JFrame for CRS Managers.
 * Provides: record new staff, view all users, view all trips (View ALL).
 * Includes a JMenuBar with File and Help menus.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class ManagerDashboard extends JFrame {

    private final CRS   crs;
    private final Staff manager;
    private final CRSGUI loginFrame;

    // ── table models kept as fields so they can be refreshed ─────────────────
    private DefaultTableModel staffModel;
    private DefaultTableModel allUsersModel;
    private DefaultTableModel allTripsModel;

    /**
     * Constructs the ManagerDashboard.
     *
     * @param crs        the shared CRS controller
     * @param manager    the logged-in manager
     * @param loginFrame reference to the login frame (used on logout)
     */
    public ManagerDashboard(CRS crs, Staff manager, CRSGUI loginFrame) {
        this.crs        = crs;
        this.manager    = manager;
        this.loginFrame = loginFrame;
        buildUI();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Main frame
    // ─────────────────────────────────────────────────────────────────────────

    /** Builds the full manager dashboard UI. */
    private void buildUI() {
        setTitle("Manager Dashboard — " + manager.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // ── Menu bar ──────────────────────────────────────────────────────────
        JMenuBar mb = new JMenuBar();
        mb.setBackground(CRSGUI.PRIMARY);
        mb.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JMenu fileMenu   = styledMenu("File");
        JMenuItem saveItem   = styledItem("Save Data",      KeyEvent.VK_S);
        JMenuItem logoutItem = styledItem("Logout",         KeyEvent.VK_L);
        JMenuItem exitItem   = styledItem("Exit",           KeyEvent.VK_Q);
        saveItem.addActionListener(e   -> doSave());
        logoutItem.addActionListener(e -> doLogout());
        exitItem.addActionListener(e   -> { CRSGUI.saveData(crs); System.exit(0); });
        fileMenu.add(saveItem); fileMenu.add(logoutItem); fileMenu.addSeparator(); fileMenu.add(exitItem);

        JMenu staffMenu  = styledMenu("Staff");
        JMenuItem addStaff = styledItem("Record New Staff", 0);
        addStaff.addActionListener(e -> openAddStaff());
        staffMenu.add(addStaff);

        JMenu helpMenu   = styledMenu("Help");
        JMenuItem aboutItem = styledItem("About", 0);
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Crisis Relief Services v2.0\nManager: " + manager.getFullName(),
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        mb.add(fileMenu); mb.add(staffMenu); mb.add(helpMenu);
        setJMenuBar(mb);

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(CRSGUI.PRIMARY);
        top.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JLabel lbl = new JLabel("Manager Dashboard   |   " + manager.getFullName());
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
        tabs.addTab("Staff Management", buildStaffPanel());
        tabs.addTab("All Users",        buildAllUsersPanel());
        tabs.addTab("All Trips",        buildAllTripsPanel());
        add(tabs, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────────────────────
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        status.setBackground(CRSGUI.ACCENT);
        status.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 218, 235)));
        JButton saveBtn = CRSGUI.successButton("Save Data");
        saveBtn.addActionListener(e -> doSave());
        status.add(new JLabel("Logged in as: " + manager.getFullName() + "  |  "));
        status.add(saveBtn);
        add(status, BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — Staff Management
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the Staff Management tab.
     *
     * @return the configured panel
     */
    private JPanel buildStaffPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        String[] cols = {"Username", "Full Name", "Phone", "Position", "Date Joined"};
        JTable table = CRSGUI.styledTable(cols);
        staffModel = (DefaultTableModel) table.getModel();
        refreshStaff();
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(CRSGUI.BG);
        JButton addBtn = CRSGUI.primaryButton("+ Record New Staff");
        addBtn.addActionListener(e -> openAddStaff());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> refreshStaff());
        btnRow.add(addBtn); btnRow.add(refreshBtn);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    /** Refreshes the staff table from the CRS model. */
    private void refreshStaff() {
        staffModel.setRowCount(0);
        for (Staff s : crs.getAllStaff()) {
            staffModel.addRow(new Object[]{
                s.getUsername(), s.getFullName(), s.getPhone(),
                s.getPosition(), s.getDateJoined()
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — All Users (View ALL)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds the All Users tab (contributes to the "View ALL" requirement).
     *
     * @return the configured panel
     */
    private JPanel buildAllUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(CRSGUI.BG);

        String[] cols = {"Username", "Full Name", "Phone", "Role"};
        JTable table = CRSGUI.styledTable(cols);
        allUsersModel = (DefaultTableModel) table.getModel();
        populateAllUsers();
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel info = new JLabel("  Total registered users: " + crs.getUsers().size());
        info.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        info.setForeground(CRSGUI.TEXT_MID);
        panel.add(info, BorderLayout.SOUTH);
        return panel;
    }

    /** Fills the All Users table. */
    private void populateAllUsers() {
        allUsersModel.setRowCount(0);
        for (User u : crs.getUsersSortedByName()) {
            String role = (u instanceof Staff)
                    ? "Staff (" + ((Staff) u).getPosition() + ")"
                    : "Volunteer";
            allUsersModel.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getPhone(), role});
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Tab — All Trips (View ALL)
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

        String[] cols = {"Trip ID", "Destination", "Crisis Type", "Trip Date", "Organizer", "Accepted/Required"};
        JTable table = CRSGUI.styledTable(cols);
        allTripsModel = (DefaultTableModel) table.getModel();
        populateAllTrips();
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Detail panel shown on row selection
        JTextArea detail = new JTextArea(3, 30);
        detail.setEditable(false);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setBorder(BorderFactory.createTitledBorder("Trip Details"));
        table.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                Trip t = crs.getTrips().get(row);
                detail.setText(
                    "Destination : " + t.getDestination() + "\n" +
                    "Description : " + t.getDescription() + "\n" +
                    "Organizer   : " + t.getOrganizer().getFullName() + "  |  " +
                    "Date: " + t.getTripDate()
                );
            }
        });
        panel.add(new JScrollPane(detail), BorderLayout.SOUTH);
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

    /** Opens the Record New Staff dialog and refreshes the table on close. */
    private void openAddStaff() {
        new RecordStaffDialog(this, crs, manager).setVisible(true);
        refreshStaff();
        populateAllUsers();
    }

    /** Saves data and shows confirmation. */
    private void doSave() {
        CRSGUI.saveData(crs);
        JOptionPane.showMessageDialog(this, "Data saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Saves, disposes, and returns to the login screen. */
    private void doLogout() {
        CRSGUI.saveData(crs);
        dispose();
        loginFrame.showLogin();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Menu helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static JMenu styledMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(Color.WHITE);
        m.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return m;
    }

    private static JMenuItem styledItem(String text, int key) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (key != 0) item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        return item;
    }
}
