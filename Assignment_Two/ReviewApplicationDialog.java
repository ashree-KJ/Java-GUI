package Assignment_Two;

import Assignment_one.Application;
import Assignment_one.CRS;
import Assignment_one.Document;
import Assignment_one.Volunteer;

import javax.swing.*;
import java.awt.*;

/**
 * ReviewApplicationDialog - Modal dialog for CRS Staff to review a volunteer application.
 * Displays volunteer details and submitted documents; allows staff to accept, reject,
 * or leave an application as NEW and to add review remarks.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class ReviewApplicationDialog extends JDialog {

    private final CRS         crs;
    private final Application application;

    /**
     * Constructs the ReviewApplicationDialog.
     *
     * @param parent      the parent JFrame
     * @param crs         the shared CRS controller
     * @param application the application being reviewed
     */
    public ReviewApplicationDialog(JFrame parent, CRS crs, Application application) {
        super(parent, "Review Application #" + application.getApplicationID(), true);
        this.crs         = crs;
        this.application = application;
        buildUI();
    }

    /**
     * Builds the review application form.
     */
    private void buildUI() {
        setSize(500, 510);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(CRSGUI.BG);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 110, 70));
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel("Application #" + application.getApplicationID());
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel statusTag = new JLabel(" " + application.getStatus() + " ");
        statusTag.setOpaque(true);
        statusTag.setBackground(statusColor(application.getStatus()));
        statusTag.setForeground(Color.WHITE);
        statusTag.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.add(title, BorderLayout.WEST);
        header.add(statusTag, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBackground(CRSGUI.BG);
        body.setBorder(BorderFactory.createEmptyBorder(10, 14, 4, 14));

        // ── Volunteer info ────────────────────────────────────────────────────
        Volunteer vol = application.getVolunteer();
        JPanel infoCard = new JPanel(new GridLayout(0, 2, 8, 6));
        infoCard.setBackground(CRSGUI.CARD);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 235)),
                BorderFactory.createTitledBorder(" Volunteer Information ")));

        addInfo(infoCard, "Name",             vol.getFullName());
        addInfo(infoCard, "Username",         vol.getUsername());
        addInfo(infoCard, "Phone",            vol.getPhone());
        addInfo(infoCard, "Application Date", application.getApplicationDate().toString());

        body.add(infoCard, BorderLayout.NORTH);

        // ── Documents ─────────────────────────────────────────────────────────
        JPanel docsCard = new JPanel(new BorderLayout(5, 5));
        docsCard.setBackground(CRSGUI.CARD);
        docsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 235)),
                BorderFactory.createTitledBorder(" Submitted Documents (" + vol.getDocuments().size() + ") ")));
        DefaultListModel<String> docModel = new DefaultListModel<>();
        if (vol.getDocuments().isEmpty()) {
            docModel.addElement("(No documents submitted)");
        } else {
            for (Document d : vol.getDocuments()) docModel.addElement(d.toString());
        }
        JList<String> docList = new JList<>(docModel);
        docList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        docsCard.add(new JScrollPane(docList), BorderLayout.CENTER);
        body.add(docsCard, BorderLayout.CENTER);

        // ── Decision ─────────────────────────────────────────────────────────
        JPanel decisionCard = new JPanel(new GridBagLayout());
        decisionCard.setBackground(CRSGUI.CARD);
        decisionCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 235)),
                BorderFactory.createTitledBorder(" Decision ")));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        String[] statuses = {"NEW", "ACCEPTED", "REJECTED"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        CRSGUI.styleCombo(statusCombo);
        statusCombo.setSelectedItem(application.getStatus());

        JTextArea remarksArea = new JTextArea(application.getRemarks() != null ? application.getRemarks() : "", 3, 22);
        remarksArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);

        CRSGUI.addRow(decisionCard, g, 0, "Status",  statusCombo);
        CRSGUI.addRow(decisionCard, g, 1, "Remarks", new JScrollPane(remarksArea));

        // Accept / Reject quick buttons
        JPanel quickRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickRow.setOpaque(false);
        JButton acceptBtn = CRSGUI.successButton("Accept");
        JButton rejectBtn = CRSGUI.dangerButton("Reject");
        acceptBtn.addActionListener(e -> statusCombo.setSelectedItem("ACCEPTED"));
        rejectBtn.addActionListener(e -> statusCombo.setSelectedItem("REJECTED"));
        quickRow.add(new JLabel("Quick:"));
        quickRow.add(acceptBtn);
        quickRow.add(rejectBtn);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        decisionCard.add(quickRow, g);

        body.add(decisionCard, BorderLayout.SOUTH);
        root.add(body, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnRow.setBackground(CRSGUI.BG);
        JButton saveBtn   = CRSGUI.primaryButton("Save Decision");
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.setFocusPainted(false);
        btnRow.add(saveBtn); btnRow.add(cancelBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        add(root);

        // ── Save action ───────────────────────────────────────────────────────
        saveBtn.addActionListener(e -> {
            String newStatus = (String) statusCombo.getSelectedItem();
            String remarks   = remarksArea.getText().trim();
            application.setStatus(newStatus);
            application.setRemarks(remarks);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this, "Application updated to: " + newStatus, "Saved", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());
    }

    /**
     * Adds a label-value pair row to the info grid panel.
     *
     * @param panel the target panel
     * @param label the field label
     * @param value the field value
     */
    private void addInfo(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(CRSGUI.TEXT_MID);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl); panel.add(val);
    }

    /**
     * Returns the background colour for a given application status.
     *
     * @param status the status string ("ACCEPTED", "REJECTED", or "NEW")
     * @return the corresponding Color
     */
    private Color statusColor(String status) {
        switch (status) {
            case "ACCEPTED": return new Color(0, 140, 60);
            case "REJECTED": return new Color(190, 30, 30);
            default:         return new Color(180, 120, 0);
        }
    }
}
