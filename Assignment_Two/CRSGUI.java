package Assignment_Two;

import Assignment_one.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * CRSGUI - Main entry point for the Crisis Relief Services GUI application.
 * Displays the login screen with a JMenuBar and routes users to role-based dashboards.
 * Implements save/load via Java serialisation for data persistence.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class CRSGUI extends JFrame {

    /** The CRS controller object shared across all GUI components */
    private CRS crs;

    /** Path used for serialised data persistence */
    public static final String DATA_FILE = "crs_data.ser";

    // ── colour palette ────────────────────────────────────────────────────────
    static final Color PRIMARY   = new Color(41, 98, 175);
    static final Color BG        = new Color(245, 247, 252);
    static final Color CARD      = Color.WHITE;
    static final Color ACCENT    = new Color(230, 237, 255);
    static final Color TEXT_DARK = new Color(30, 40, 60);
    static final Color TEXT_MID  = new Color(90, 100, 130);

    /**
     * Constructor - loads data and builds the login window.
     */
    public CRSGUI() {
        crs = loadData();
        buildLoginUI();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Login UI
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds and displays the login user interface with a menu bar.
     */
    private void buildLoginUI() {
        setTitle("Crisis Relief Services — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 380);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Menu bar ──────────────────────────────────────────────────────────
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(PRIMARY);
        menuBar.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JMenu fileMenu = createMenu("File");
        JMenuItem exitItem = createMenuItem("Exit", KeyEvent.VK_Q);
        exitItem.addActionListener(e -> { saveData(crs); System.exit(0); });
        fileMenu.add(exitItem);

        JMenu helpMenu = createMenu("Help");
        JMenuItem aboutItem = createMenuItem("About CRS", 0);
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Crisis Relief Services v2.0\nStudent: Aaditya Kumar Jaiswal\nID: e2300549",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // ── Main panel ────────────────────────────────────────────────────────
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // Banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JLabel appTitle = new JLabel("Crisis Relief Services");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appTitle.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Volunteer Management System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(190, 210, 255));
        JPanel bannerText = new JPanel(new GridLayout(2, 1, 0, 2));
        bannerText.setOpaque(false);
        bannerText.add(appTitle);
        bannerText.add(subtitle);
        banner.add(bannerText, BorderLayout.CENTER);
        root.add(banner, BorderLayout.NORTH);

        // Card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 218, 235)),
                BorderFactory.createEmptyBorder(20, 32, 20, 32)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 5, 7, 5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        JTextField usernameField = styledField(16);
        JPasswordField passwordField = styledPass(16);
        String[] roles = {"Manager", "Staff", "Volunteer"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        styleCombo(roleCombo);

        addRow(card, g, 0, "Username",  usernameField);
        addRow(card, g, 1, "Password",  passwordField);
        addRow(card, g, 2, "Login As",  roleCombo);

        root.add(card, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 14));
        btnRow.setBackground(BG);

        JButton loginBtn  = primaryButton("Login");
        JButton signUpBtn = new JButton("Sign Up as Volunteer");
        signUpBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        signUpBtn.setFocusPainted(false);
        signUpBtn.setPreferredSize(new Dimension(185, 32));

        btnRow.add(loginBtn);
        btnRow.add(signUpBtn);
        root.add(btnRow, BorderLayout.SOUTH);
        add(root);

        // ── Login action ──────────────────────────────────────────────────────
        ActionListener loginAction = e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role     = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                error("Please enter both username and password.");
                return;
            }
            User user = crs.login(username, password);
            if (user == null) {
                error("Invalid username or password.");
                return;
            }
            if ("Manager".equals(role)) {
                if (!(user instanceof Staff) || !((Staff) user).getPosition().equalsIgnoreCase("Manager")) {
                    error("Access denied. Not a Manager account.");
                    return;
                }
                dispose();
                new ManagerDashboard(crs, (Staff) user, this).setVisible(true);
            } else if ("Staff".equals(role)) {
                if (!(user instanceof Staff)) {
                    error("Access denied. Not a Staff account.");
                    return;
                }
                dispose();
                new StaffDashboard(crs, (Staff) user, this).setVisible(true);
            } else {
                if (!(user instanceof Volunteer)) {
                    error("Access denied. Not a Volunteer account.");
                    return;
                }
                dispose();
                new VolunteerDashboard(crs, (Volunteer) user, this).setVisible(true);
            }
        };

        loginBtn.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);

        signUpBtn.addActionListener(e -> new SignUpDialog(this, crs).setVisible(true));

        setVisible(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Persistence
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Saves CRS data to disk using serialisation.
     *
     * @param crs the CRS object to save
     */
    public static void saveData(CRS crs) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(crs);
            oos.writeInt(Trip.getNextTripID());
            oos.writeInt(Application.getNextApplicationID());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Error saving data: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads CRS data from disk; returns a fresh CRS instance if no file exists.
     *
     * @return the loaded (or new) CRS object
     */
    public static CRS loadData() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return new CRS();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            CRS loaded = (CRS) ois.readObject();
            Trip.setNextTripID(ois.readInt());
            Application.setNextApplicationID(ois.readInt());
            return loaded;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Could not load data — starting fresh.\n" + ex.getMessage(),
                    "Load Warning", JOptionPane.WARNING_MESSAGE);
            return new CRS();
        }
    }

    /**
     * Re-shows the login screen (called after logout).
     */
    public void showLogin() {
        SwingUtilities.invokeLater(CRSGUI::new);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Shared UI helpers (package-visible so dashboards can reuse them)
    // ─────────────────────────────────────────────────────────────────────────

    /** Creates a styled text field. */
    static JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 200, 220)),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        return f;
    }

    /** Creates a styled password field. */
    static JPasswordField styledPass(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 200, 220)),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        return f;
    }

    /** Styles a combo box. */
    static void styleCombo(JComboBox<?> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
    }

    /** Creates a filled primary button. */
    static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(110, 32));
        return b;
    }

    /** Creates a success/green button. */
    static JButton successButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(0, 140, 80));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    /** Creates a danger/red button. */
    static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(190, 40, 40));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    /** Adds a label+component row to a GridBagLayout panel. */
    static void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0; g.gridy = row; g.weightx = 0; g.gridwidth = 1;
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_MID);
        p.add(lbl, g);
        g.gridx = 1; g.weightx = 1;
        p.add(comp, g);
    }

    /** Builds a styled table with given column names. */
    static JTable styledTable(String[] cols) {
        javax.swing.table.DefaultTableModel m =
                new javax.swing.table.DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int r, int c) { return false; }
                };
        JTable t = new JTable(m);
        t.setRowHeight(24);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(ACCENT);
        t.setGridColor(new Color(225, 230, 245));
        t.setSelectionBackground(new Color(200, 215, 255));
        t.setFillsViewportHeight(true);
        return t;
    }

    /** Creates a menu with white foreground. */
    private static JMenu createMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(Color.WHITE);
        m.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return m;
    }

    /** Creates a menu item with an optional accelerator key. */
    private static JMenuItem createMenuItem(String text, int key) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (key != 0) item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        return item;
    }

    /** Shows an error dialog. */
    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Entry point
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(CRSGUI::new);
    }
}
