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
 * SensorReadingsPanel — exact match to Sentinel design pattern.
 *
 * Database table expected: sensorreadings
 * Columns: reading_id, device_id, sensor_type, value, unit, timestamp
 */
public class SensorReadingsPanel extends JPanel implements ActionListener {

    // Form fields
    private final JTextField idField = new JTextField();
    private final JComboBox<String> deviceCombo = new JComboBox<>();
    private final JTextField sensorTypeField = new JTextField();
    private final JTextField valueField = new JTextField();
    private final JTextField unitField = new JTextField();
    private final JTextField timestampField = new JTextField();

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

    // Colors from mockup
    private static final Color DARK_MAROON = new Color(80, 15, 15);
    private static final Color BG_COLOR = new Color(245, 240, 240);

    private static final Dimension PANEL_SIZE = new Dimension(1280, 720);

    public SensorReadingsPanel() {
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

            if (tabName.equals("Sensor Readings")) {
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

        // Reading ID field
        addLabelledField("Reading_ID", idField, labelX, formStartY, fieldX, fieldWidth, fieldHeight);
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));

        // Device ComboBox (special handling)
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

        // Other fields
        addLabelledField("Sensor_Type", sensorTypeField, labelX, formStartY + rowGap * 2, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Value", valueField, labelX, formStartY + rowGap * 3, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Unit", unitField, labelX, formStartY + rowGap * 4, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Timestamp", timestampField, labelX, formStartY + rowGap * 5, fieldX, fieldWidth, fieldHeight);
        timestampField.setEditable(false);
        timestampField.setBackground(new Color(240, 240, 240));

        // Style all fields
        LineBorder fieldBorder = new LineBorder(DARK_MAROON, 2);
        idField.setBorder(fieldBorder);
        sensorTypeField.setBorder(fieldBorder);
        valueField.setBorder(fieldBorder);
        unitField.setBorder(fieldBorder);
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
        String[] columns = {"reading_id", "device_id", "device_name", "sensor_type", "value", "unit", "timestamp"};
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
        scroll.setBounds(40, 480, 1200, 200);
        scroll.setBorder(new LineBorder(DARK_MAROON, 2));
        add(scroll);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    idField.setText(String.valueOf(model.getValueAt(r, 0)));
                    int deviceId = (int) model.getValueAt(r, 1);
                    String deviceName = String.valueOf(model.getValueAt(r, 2));
                    // Set combo box to show the device
                    deviceCombo.setSelectedItem(deviceId + " - " + deviceName);
                    sensorTypeField.setText(String.valueOf(model.getValueAt(r, 3)));
                    valueField.setText(String.valueOf(model.getValueAt(r, 4)));
                    unitField.setText(String.valueOf(model.getValueAt(r, 5)));
                    timestampField.setText(String.valueOf(model.getValueAt(r, 6)));
                }
            }
        });

        // Load devices into combo box and readings into table
        loadDevices();
        loadReadings();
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
        String sensorType = sensorTypeField.getText().trim();
        String value = valueField.getText().trim();
        String unit = unitField.getText().trim();

        try (Connection con = DB.getConnection()) {
            if (src == addBtn) {
                if (deviceCombo.getSelectedItem() == null || sensorType.isEmpty() || value.isEmpty() || unit.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Get selected device ID from combo box
                String selectedDevice = (String) deviceCombo.getSelectedItem();
                Integer deviceId = deviceMap.get(selectedDevice);

                if (deviceId == null) {
                    JOptionPane.showMessageDialog(this, "Please select a valid device.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO sensorreadings (device_id, sensor_type, value, unit, timestamp) VALUES (?, ?, ?, ?, NOW())"
                );
                ps.setInt(1, deviceId);
                ps.setString(2, sensorType);
                ps.setString(3, value);
                ps.setString(4, unit);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Sensor reading added.");
                loadReadings();
                clearForm();

            } else if (src == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a reading to update.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String selectedDevice = (String) deviceCombo.getSelectedItem();
                Integer deviceId = deviceMap.get(selectedDevice);

                if (deviceId == null) {
                    JOptionPane.showMessageDialog(this, "Please select a valid device.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE sensorreadings SET device_id=?, sensor_type=?, value=?, unit=?, timestamp=NOW() WHERE reading_id=?"
                );
                ps.setInt(1, deviceId);
                ps.setString(2, sensorType);
                ps.setString(3, value);
                ps.setString(4, unit);
                ps.setInt(5, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Sensor reading updated.");
                loadReadings();
                clearForm();

            } else if (src == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a reading to delete.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this reading?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                PreparedStatement ps = con.prepareStatement("DELETE FROM sensorreadings WHERE reading_id=?");
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Sensor reading deleted.");
                loadReadings();
                clearForm();

            } else if (src == loadBtn) {
                loadReadings();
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

    //Load sensor readings from database into the table
    private void loadReadings() {
        model.setRowCount(0);
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT sr.reading_id, sr.device_id, d.name as device_name, sr.sensor_type, sr.value, sr.unit, sr.timestamp " +
                             "FROM sensorreadings sr " +
                             "LEFT JOIN devices d ON sr.device_id = d.device_id " +
                             "ORDER BY sr.reading_id DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("reading_id"),
                        rs.getInt("device_id"),
                        rs.getString("device_name"),
                        rs.getString("sensor_type"),
                        rs.getString("value"),
                        rs.getString("unit"),
                        rs.getString("timestamp")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearForm() {
        idField.setText("");
        deviceCombo.setSelectedIndex(deviceCombo.getItemCount() > 0 ? 0 : -1);
        sensorTypeField.setText("");
        valueField.setText("");
        unitField.setText("");
        timestampField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("SENTINEL - Sensor Readings");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            SensorReadingsPanel panel = new SensorReadingsPanel();
            f.setContentPane(panel);
            f.setSize(PANEL_SIZE);
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}