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

//UserPanel — exact match to Sentinel_User Tab design-03 mock-up.

public class UserPanel extends JPanel implements ActionListener {

    // Form fields
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField roleField = new JTextField();
    private final JTextField createdField = new JTextField();
    private final JTextField updatedField = new JTextField();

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

    public UserPanel() {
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

            if (tabName.equals("Users")) {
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

        // SENTINEL label (will be positioned on white area of header)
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

        addLabelledField("User_ID", idField, labelX, formStartY, fieldX, fieldWidth, fieldHeight);
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));

        addLabelledField("User_name", nameField, labelX, formStartY + rowGap, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Email_address", emailField, labelX, formStartY + rowGap * 2, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Password", passwordField, labelX, formStartY + rowGap * 3, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Role", roleField, labelX, formStartY + rowGap * 4, fieldX, fieldWidth, fieldHeight);
        addLabelledField("Created_Date", createdField, labelX, formStartY + rowGap * 5, fieldX, fieldWidth, fieldHeight);
        createdField.setEditable(false);
        createdField.setBackground(new Color(240, 240, 240));
        addLabelledField("Updated_Date", updatedField, labelX, formStartY + rowGap * 6, fieldX, fieldWidth, fieldHeight);
        updatedField.setEditable(false);
        updatedField.setBackground(new Color(240, 240, 240));

        // Style all fields
        LineBorder fieldBorder = new LineBorder(DARK_MAROON, 2);
        idField.setBorder(fieldBorder);
        nameField.setBorder(fieldBorder);
        emailField.setBorder(fieldBorder);
        passwordField.setBorder(fieldBorder);
        roleField.setBorder(fieldBorder);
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
        String[] columns = {"user_id", "name", "email", "role", "created_at", "updated_at"};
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
                    emailField.setText(String.valueOf(model.getValueAt(r, 2)));
                    roleField.setText(String.valueOf(model.getValueAt(r, 3)));
                    createdField.setText(String.valueOf(model.getValueAt(r, 4)));
                    updatedField.setText(String.valueOf(model.getValueAt(r, 5)));
                    passwordField.setText("");
                }
            }
        });

        loadUsers();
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
        // Create the curved notch shape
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

    private void addLabelledField(String label, JPasswordField field, int labelX, int y, int fieldX, int fieldW, int fieldH) {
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
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = roleField.getText().trim();

        try (Connection con = DB.getConnection()) {
            if (src == addBtn) {
                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || role.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Users (name, email, password, role, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())"
                );
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.setString(4, role);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User added.");
                loadUsers();
                clearForm();

            } else if (src == updateBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a user to update.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE Users SET name=?, email=?, password=?, role=?, updated_at=NOW() WHERE user_id=?"
                );
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.setString(4, role);
                ps.setInt(5, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User updated.");
                loadUsers();
                clearForm();

            } else if (src == deleteBtn) {
                if (idField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Select a user to delete.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
                PreparedStatement ps = con.prepareStatement("DELETE FROM Users WHERE user_id=?");
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User deleted.");
                loadUsers();
                clearForm();

            } else if (src == loadBtn) {
                loadUsers();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadUsers() {
        model.setRowCount(0);
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT user_id, name, email, role, created_at, updated_at FROM Users ORDER BY user_id");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("role"),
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
        emailField.setText("");
        passwordField.setText("");
        roleField.setText("");
        createdField.setText("");
        updatedField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("SENTINEL - Users");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            UserPanel panel = new UserPanel();
            f.setContentPane(panel);
            f.setSize(PANEL_SIZE);
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}