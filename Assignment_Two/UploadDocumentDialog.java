package Assignment_Two;

import Assignment_one.CRS;
import Assignment_one.Document;
import Assignment_one.Volunteer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * UploadDocumentDialog - Modal dialog for a Volunteer to upload a supporting document.
 * Supports document type selection, optional expiry date, and file path selection via
 * a JFileChooser.
 *
 * @author Aaditya Kumar Jaiswal
 * @studentID e2300549
 * @version 2.0
 */
public class UploadDocumentDialog extends JDialog {

    private final CRS       crs;
    private final Volunteer volunteer;

    /**
     * Constructs the UploadDocumentDialog.
     *
     * @param parent    the parent JFrame
     * @param crs       the shared CRS controller
     * @param volunteer the volunteer uploading the document
     */
    public UploadDocumentDialog(JFrame parent, CRS crs, Volunteer volunteer) {
        super(parent, "Upload Document", true);
        this.crs       = crs;
        this.volunteer = volunteer;
        buildUI();
    }

    /**
     * Builds and populates the upload document form.
     */
    private void buildUI() {
        setSize(440, 320);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CRSGUI.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(100, 45, 145));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel("Upload Supporting Document");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CRSGUI.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 28, 10, 28));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 5, 8, 5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        String[] docTypes = {"PASSPORT", "CERTIFICATE", "VISA"};
        JComboBox<String> typeCombo = new JComboBox<>(docTypes);
        CRSGUI.styleCombo(typeCombo);

        JTextField expiryField = CRSGUI.styledField(18);
        expiryField.setText("YYYY-MM-DD (optional)");
        expiryField.setForeground(Color.GRAY);
        expiryField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (expiryField.getText().startsWith("YYYY")) {
                    expiryField.setText("");
                    expiryField.setForeground(CRSGUI.TEXT_DARK);
                }
            }
        });

        JTextField fileField = CRSGUI.styledField(14);
        fileField.setEditable(false);
        JButton browseBtn = new JButton("Browse…");
        browseBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        browseBtn.setFocusPainted(false);
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Image / PDF files", "jpg", "jpeg", "png", "gif", "bmp", "pdf"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                fileField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel fileRow = new JPanel(new BorderLayout(5, 0));
        fileRow.setOpaque(false);
        fileRow.add(fileField, BorderLayout.CENTER);
        fileRow.add(browseBtn, BorderLayout.EAST);

        CRSGUI.addRow(form, g, 0, "Document Type", typeCombo);
        CRSGUI.addRow(form, g, 1, "Expiry Date",   expiryField);
        CRSGUI.addRow(form, g, 2, "File",           fileRow);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnRow.setBackground(CRSGUI.BG);
        JButton uploadBtn = CRSGUI.primaryButton("Upload");
        uploadBtn.setBackground(new Color(100, 45, 145));
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelBtn.setFocusPainted(false);
        btnRow.add(uploadBtn); btnRow.add(cancelBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        add(root);

        // ── Upload action ─────────────────────────────────────────────────────
        uploadBtn.addActionListener(e -> {
            String type    = (String) typeCombo.getSelectedItem();
            String expStr  = expiryField.getText().trim();
            String imgFile = fileField.getText().trim();

            if (imgFile.isEmpty()) {
                error("Please select a file using the Browse button.");
                return;
            }
            LocalDate expiry = null;
            if (!expStr.isEmpty() && !expStr.startsWith("YYYY")) {
                try {
                    expiry = LocalDate.parse(expStr);
                } catch (DateTimeParseException ex) {
                    error("Invalid expiry date. Use YYYY-MM-DD or leave blank.");
                    return;
                }
            }

            Document doc = new Document(type, expiry, imgFile);
            volunteer.addDocument(doc);
            CRSGUI.saveData(crs);
            JOptionPane.showMessageDialog(this, "Document uploaded successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());
    }

    /**
     * Shows a validation error dialog.
     *
     * @param msg the message to display
     */
    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
