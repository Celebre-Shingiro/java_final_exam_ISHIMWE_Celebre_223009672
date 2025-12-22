package sentinel.general;

import sentinel.util.DB;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DevicesPanel extends JPanel implements ActionListener {

    // Form fields
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField typeField = new JTextField();
    private final JTextField statusField = new JTextField();
    private final JTextField createdByField = new JTextField();
    private final JTextField createdField = new JTextField();
    private final JTextField updatedField = new JTextField();

    // Logged-in user ID (you should set this when user logs in)
    // For now, using a static variable.
    private static int loggedInUserId = 1; // Default to user 1 for testing

    // Buttons
    private final JButton addBtn = new JButton("Add");
    private final JButton updateBtn = new JButton("Update");
    private final JButton deleteBtn = new JButton("Delete");
    private final JButton loadBtn = new JButton("Load");

    // Table
    private final DefaultTableModel model;
    private final JTable table;

    // Colors
    private static final Color DARK_MAROON = new Color(80, 15, 15);
    private static final Color BG_COLOR = new Color(245, 240, 240);

    private static final Dimension PANEL_SIZE = new Dimension(1280, 720);

    public DevicesPanel() {
        setLayout(null);
        setPreferredSize(PANEL_SIZE);
        setBackground(BG_COLOR);

        // === Tab Buttons ===
        String[] tabs = {"Dashboard", "Users", "Devices", "Sensor Readings", "Alerts"};
        int tabX = 5;
        int tabY = 75;
        int tabWidth = 145;
        int tabHeight = 50;
        int tabGap = 3;

        for (String tabName : tabs) {
            JButton tabBtn = new JButton(tabName);
            tabBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
            tabBtn.setFocusPainted(false);

            if (tabName.equals("Devices")) {
                // Active tab: white with dark text
                tabBtn.setBackground(Color.WHITE);
                tabBtn.setForeground(DARK_MAROON);
                tabBtn.setBorder(BorderFactory.createLineBorder(DARK_MAROON, 2));
            } else {
                // Inactive tabs: dark maroon with white text
                tabBtn.setBackground(DARK_MAROON);
                tabBtn.setForeground(Color.WHITE);
                tabBtn.setBorder(BorderFactory.createEmptyBorder());
            }

            tabBtn.setBounds(tabX, tabY, tabWidth, tabHeight);
            add(tabBtn);
            tabX += tabWidth + tabGap;
        }

        // SENTINEL label
        JLabel sentinelLabel = new JLabel("SENTINEL");
        sentinelLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        sentinelLabel.setForeground(DARK_MAROON);
        sentinelLabel.setBounds(1056, 42, 220, 50);
        add(sentinelLabel);

        // === Form Section ===
        int formStartY = 160;
        int labelX = 40;
        int fieldX = 200;
        int fieldWidth = 280;
        int fieldHeight = 35;
        int rowGap = 50;

        addLabelledField("Device_ID", idField, labelX, formStartY, fieldX, fieldWidth, fieldHeight);
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));

        addLabelledField("Device_name", nameField, labelX, formStartY + rowGap, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Type", typeField, labelX, formStartY + rowGap * 2, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Status", statusField, labelX, formStartY + rowGap * 3, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Created_by", createdByField, labelX, formStartY + rowGap * 4, fieldX, fieldWidth, fieldHeight);
        createdByField.setEditable(false);
        createdByField.setBackground(new Color(240, 240, 240));
        createdByField.setText(String.valueOf(loggedInUserId)); // Auto-populate with logged-in user
        addLabelledField("Created_at", createdField, labelX, formStartY + rowGap * 5, fieldX, fieldWidth, fieldHeight);
        createdField.setEditable(false);
        createdField.setBackground(new Color(240, 240, 240));
        addLabelledField("Updated_at", updatedField, labelX, formStartY + rowGap * 6, fieldX, fieldWidth, fieldHeight);
        updatedField.setEditable(false);
        updatedField.setBackground(new Color(240, 240, 240));

        // Style all fields
        LineBorder fieldBorder = new LineBorder(DARK_MAROON, 2);
        idField.setBorder(fieldBorder);
        nameField.setBorder(fieldBorder);
        typeField.setBorder(fieldBorder);
        statusField.setBorder(fieldBorder);
        createdByField.setBorder(fieldBorder);
        createdField.setBorder(fieldBorder);
        updatedField.setBorder(fieldBorder);

        // === Action Buttons ===
        int btnX = 550;
        int btnY = formStartY + 20;
        int btnWidth = 150;
        int btnHeight = 40;
        int btnGap = 55;

        setupButton(addBtn, btnX, btnY, btnWidth, btnHeight);
        btnY += btnGap;
        setupButton(updateBtn, btnX, btnY, btnWidth, btnHeight);
        btnY += btnGap;
        setupButton(deleteBtn, btnX, btnY, btnWidth, btnHeight);
        btnY += btnGap;
        setupButton(loadBtn, btnX, btnY, btnWidth, btnHeight);

        add(addBtn);
        add(updateBtn);
        add(deleteBtn);
        add(loadBtn);

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        loadBtn.addActionListener(this);

        // === Table Section ===
        String[] columns = {"device_id", "name", "type", "status", "created_by", "created_at", "updated_at"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setBackground(DARK_MAROON);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 35));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(40, 520, 1200, 160);
        scroll.setBorder(new LineBorder(DARK_MAROON, 2));
        add(scroll);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    idField.setText(String.valueOf(model.getValueAt(r, 0)));
                    nameField.setText(String.valueOf(model.getValueAt(r, 1)));
                    typeField.setText(String.valueOf(model.getValueAt(r, 2)));
                    statusField.setText(String.valueOf(model.getValueAt(r, 3)));
                    createdByField.setText(String.valueOf(model.getValueAt(r, 4)));
                    createdField.setText(String.valueOf(model.getValueAt(r, 5)));
                    updatedField.setText(String.valueOf(model.getValueAt(r, 6)));
                }
            }
        });

        loadDevices();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Background
        g2.setColor(BG_COLOR);
        g2.fillRect(0, 0, w, h);

        // Main dark maroon header bar
        g2.setColor(DARK_MAROON);
        g2.fillRect(0, 0, w, 130);

        // White curved cutout on the right side
        g2.setColor(BG_COLOR);
        int notchWidth = 280;
        int notchHeight = 140;
        int notchX = w - notchWidth + 50;
        int notchY = 0;
        RoundRectangle2D notch = new RoundRectangle2D.Double(notchX, notchY, notchWidth, notchHeight, 100, 100);
        g2.fill(notch);

        //Sentinel logo text
        String title = "SENTINEL";
        Font font = new Font("SansSerif", Font.BOLD, 30);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int textX = 1050;
        int textY = 70;

        int iIndex = title.indexOf('I');
        if (iIndex >= 0) {
            int dotX = textX + fm.stringWidth(title.substring(0, iIndex)) + fm.charWidth('I') / 2 - 4;
            int dotY = 40;
            g2.setColor(DARK_MAROON);
            g2.fillOval(dotX, dotY, 10, 10);
        }

        g2.dispose();
    }

    private void addLabelledField(String label, JTextField field, int labelX, int y, int fieldX, int fieldW, int fieldH) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lbl.setForeground(DARK_MAROON);
        lbl.setBounds(labelX, y + 8, 140, 25);
        field.setBounds(fieldX, y, fieldW, fieldH);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        add(lbl);
        add(field);
    }

    private void setupButton(JButton btn, int x, int y, int w, int h) {
        btn.setBounds(x, y, w, h);
        btn.setBackground(DARK_MAROON);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        String name = nameField.getText().trim();
        String type = typeField.getText().trim();
        String status = statusField.getText().trim();
        int createdBy = loggedInUserId; // Use logged-in user ID

        try (Connection con = DB.getConnection()) {
            if (src == addBtn) {
                if (name.isEmpty() || type.isEmpty() || status.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO devices (name, type, status, created_by, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())"
                );
                ps.setString(1, name);
                ps.setString(2, type);
                ps.setString(3, status);
                ps.setInt(4, createdBy);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Device added.");
                loadDevices();
                clearForm();

            } else if (src == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a device to update.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE devices SET name=?, type=?, status=?, updated_at=NOW() WHERE device_id=?"
                );
                ps.setString(1, name);
                ps.setString(2, type);
                ps.setString(3, status);
                ps.setInt(4, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Device updated.");
                loadDevices();
                clearForm();

            } else if (src == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a device to delete.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this device?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                PreparedStatement ps = con.prepareStatement("DELETE FROM devices WHERE device_id=?");
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Device deleted.");
                loadDevices();
                clearForm();

            } else if (src == loadBtn) {
                loadDevices();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDevices() {
        model.setRowCount(0);
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT device_id, name, type, status, created_by, created_at, updated_at FROM devices ORDER BY device_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("device_id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getString("status"),
                        rs.getString("created_by"),
                        rs.getString("created_at"),
                        rs.getString("updated_at")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        typeField.setText("");
        statusField.setText("");
        createdByField.setText(String.valueOf(loggedInUserId)); // Reset to logged-in user
        createdField.setText("");
        updatedField.setText("");
    }

    /**
     * Call this method to set the logged-in user ID when user logs in.
     * Example: DevicesPanel.setLoggedInUserId(userId);
     */
    public static void setLoggedInUserId(int userId) {
        loggedInUserId = userId;
    }


    //Get the current logged-in user ID.

    public static int getLoggedInUserId() {
        return loggedInUserId;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("SENTINEL - Devices");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            DevicesPanel panel = new DevicesPanel();
            f.setContentPane(panel);
            f.setSize(PANEL_SIZE);
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}