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
import java.util.HashMap;
import java.util.Map;

/**
 * AlertsPanel — exact match to Sentinel design pattern.
 *
 * Database table expected: alerts
 * Columns: alert_id, device_id, sensor_type, message, severity, trigger_value, timestamp, is_resolved
 */
public class AlertsPanel extends JPanel implements ActionListener {

    // Form fields
    private final JTextField idField = new JTextField();
    private final JComboBox<String> deviceCombo = new JComboBox<>();
    private final JComboBox<String> sensorTypeCombo = new JComboBox<>();
    private final JTextField messageField = new JTextField();
    private final JTextField severityField = new JTextField();
    private final JTextField triggerValueField = new JTextField();
    private final JTextField timestampField = new JTextField();
    private final JComboBox<String> isResolvedCombo = new JComboBox<>(new String[]{"0", "1"});

    // Map to store device_id -> device_name mapping
    private final Map<String, Integer> deviceMap = new HashMap<>();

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

    public AlertsPanel() {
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

            if (tabName.equals("Alerts")) {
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

        // Alert ID field
        addLabelledField("Alert_ID", idField, labelX, formStartY, fieldX, fieldWidth, fieldHeight);
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));

        // Device ComboBox
        JLabel deviceLabel = new JLabel("Device");
        deviceLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        deviceLabel.setForeground(DARK_MAROON);
        deviceLabel.setBounds(labelX, formStartY + rowGap + 8, 140, 25);
        add(deviceLabel);

        deviceCombo.setBounds(fieldX, formStartY + rowGap, fieldWidth, fieldHeight);
        deviceCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deviceCombo.setBackground(Color.WHITE);
        deviceCombo.setBorder(new LineBorder(DARK_MAROON, 2));
        add(deviceCombo);

        // Sensor Type ComboBox
        JLabel sensorTypeLabel = new JLabel("Sensor_Type");
        sensorTypeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sensorTypeLabel.setForeground(DARK_MAROON);
        sensorTypeLabel.setBounds(labelX, formStartY + rowGap * 2 + 8, 140, 25);
        add(sensorTypeLabel);

        sensorTypeCombo.setBounds(fieldX, formStartY + rowGap * 2, fieldWidth, fieldHeight);
        sensorTypeCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sensorTypeCombo.setBackground(Color.WHITE);
        sensorTypeCombo.setBorder(new LineBorder(DARK_MAROON, 2));
        sensorTypeCombo.setEditable(true); // Allow custom entries
        add(sensorTypeCombo);

        // Other fields
        addLabelledField("Message", messageField, labelX, formStartY + rowGap * 3, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Severity", severityField, labelX, formStartY + rowGap * 4, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Trigger_Value", triggerValueField, labelX, formStartY + rowGap * 5, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Timestamp", timestampField, labelX, formStartY + rowGap * 6, fieldX, fieldWidth, fieldHeight);
        timestampField.setEditable(false);
        timestampField.setBackground(new Color(240, 240, 240));

        // Is Resolved ComboBox
        JLabel resolvedLabel = new JLabel("Is_Resolved");
        resolvedLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resolvedLabel.setForeground(DARK_MAROON);
        resolvedLabel.setBounds(labelX, formStartY + rowGap * 7 + 8, 140, 25);
        add(resolvedLabel);

        isResolvedCombo.setBounds(fieldX, formStartY + rowGap * 7, fieldWidth, fieldHeight);
        isResolvedCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        isResolvedCombo.setBackground(Color.WHITE);
        isResolvedCombo.setBorder(new LineBorder(DARK_MAROON, 2));
        add(isResolvedCombo);

        // Style all fields
        LineBorder fieldBorder = new LineBorder(DARK_MAROON, 2);
        idField.setBorder(fieldBorder);
        messageField.setBorder(fieldBorder);
        severityField.setBorder(fieldBorder);
        triggerValueField.setBorder(fieldBorder);
        timestampField.setBorder(fieldBorder);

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
        String[] columns = {"alert_id", "device_id", "device_name", "sensor_type", "message", "severity", "trigger_value", "timestamp", "is_resolved"};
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
        scroll.setBounds(40, 560, 1200, 120);
        scroll.setBorder(new LineBorder(DARK_MAROON, 2));
        add(scroll);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    idField.setText(String.valueOf(model.getValueAt(r, 0)));
                    int deviceId = (int) model.getValueAt(r, 1);
                    String deviceName = String.valueOf(model.getValueAt(r, 2));
                    deviceCombo.setSelectedItem(deviceId + " - " + deviceName);
                    sensorTypeCombo.setSelectedItem(String.valueOf(model.getValueAt(r, 3)));
                    messageField.setText(String.valueOf(model.getValueAt(r, 4)));
                    severityField.setText(String.valueOf(model.getValueAt(r, 5)));
                    triggerValueField.setText(String.valueOf(model.getValueAt(r, 6)));
                    timestampField.setText(String.valueOf(model.getValueAt(r, 7)));
                    isResolvedCombo.setSelectedItem(String.valueOf(model.getValueAt(r, 8)));
                }
            }
        });

        // Load devices, sensor types and alerts
        loadDevices();
        loadSensorTypes();
        loadAlerts();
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

        // Sentinel text logo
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
        String sensorType = (String) sensorTypeCombo.getSelectedItem();
        if (sensorType != null) {
            sensorType = sensorType.trim();
        }
        String message = messageField.getText().trim();
        String severity = severityField.getText().trim();
        String triggerValue = triggerValueField.getText().trim();
        String isResolved = (String) isResolvedCombo.getSelectedItem();

        try (Connection con = DB.getConnection()) {
            if (src == addBtn) {
                if (deviceCombo.getSelectedItem() == null || sensorType == null || sensorType.isEmpty() ||
                        message.isEmpty() || severity.isEmpty() || triggerValue.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String selectedDevice = (String) deviceCombo.getSelectedItem();
                Integer deviceId = deviceMap.get(selectedDevice);

                if (deviceId == null) {
                    JOptionPane.showMessageDialog(this, "Please select a valid device.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO alerts (device_id, sensor_type, message, severity, trigger_value, timestamp, is_resolved) VALUES (?, ?, ?, ?, ?, NOW(), ?)"
                );
                ps.setInt(1, deviceId);
                ps.setString(2, sensorType);
                ps.setString(3, message);
                ps.setString(4, severity);
                ps.setString(5, triggerValue);
                ps.setInt(6, Integer.parseInt(isResolved));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Alert added.");
                loadAlerts();
                clearForm();

            } else if (src == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select an alert to update.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String selectedDevice = (String) deviceCombo.getSelectedItem();
                Integer deviceId = deviceMap.get(selectedDevice);

                if (deviceId == null) {
                    JOptionPane.showMessageDialog(this, "Please select a valid device.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE alerts SET device_id=?, sensor_type=?, message=?, severity=?, trigger_value=?, is_resolved=? WHERE alert_id=?"
                );
                ps.setInt(1, deviceId);
                ps.setString(2, sensorType);
                ps.setString(3, message);
                ps.setString(4, severity);
                ps.setString(5, triggerValue);
                ps.setInt(6, Integer.parseInt(isResolved));
                ps.setInt(7, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Alert updated.");
                loadAlerts();
                clearForm();

            } else if (src == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select an alert to delete.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this alert?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                PreparedStatement ps = con.prepareStatement("DELETE FROM alerts WHERE alert_id=?");
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Alert deleted.");
                loadAlerts();
                clearForm();

            } else if (src == loadBtn) {
                loadAlerts();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Load devices from database into the combo box
    private void loadDevices() {
        deviceCombo.removeAllItems();
        deviceMap.clear();

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT device_id, name FROM devices ORDER BY device_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int deviceId = rs.getInt("device_id");
                String deviceName = rs.getString("name");
                String displayText = deviceId + " - " + deviceName;
                deviceCombo.addItem(displayText);
                deviceMap.put(displayText, deviceId);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    //Load sensor types from database into the combo box
    private void loadSensorTypes() {
        sensorTypeCombo.removeAllItems();

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT DISTINCT sensor_type FROM sensorreadings ORDER BY sensor_type");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String sensorType = rs.getString("sensor_type");
                if (sensorType != null && !sensorType.isEmpty()) {
                    sensorTypeCombo.addItem(sensorType);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    //Load alerts from database into the table
    private void loadAlerts() {
        model.setRowCount(0);
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT a.alert_id, a.device_id, d.name as device_name, a.sensor_type, a.message, a.severity, a.trigger_value, a.timestamp, a.is_resolved " +
                             "FROM alerts a " +
                             "LEFT JOIN devices d ON a.device_id = d.device_id " +
                             "ORDER BY a.alert_id DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("alert_id"),
                        rs.getInt("device_id"),
                        rs.getString("device_name"),
                        rs.getString("sensor_type"),
                        rs.getString("message"),
                        rs.getString("severity"),
                        rs.getString("trigger_value"),
                        rs.getString("timestamp"),
                        rs.getInt("is_resolved")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearForm() {
        idField.setText("");
        deviceCombo.setSelectedIndex(deviceCombo.getItemCount() > 0 ? 0 : -1);
        sensorTypeCombo.setSelectedIndex(sensorTypeCombo.getItemCount() > 0 ? 0 : -1);
        messageField.setText("");
        severityField.setText("");
        triggerValueField.setText("");
        timestampField.setText("");
        isResolvedCombo.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("SENTINEL - Alerts");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            AlertsPanel panel = new AlertsPanel();
            f.setContentPane(panel);
            f.setSize(PANEL_SIZE);
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}