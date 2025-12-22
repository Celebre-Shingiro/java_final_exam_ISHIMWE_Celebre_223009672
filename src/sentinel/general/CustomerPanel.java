package sentinel.general;

import sentinel.util.DB;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * CustomerPanel — displays alert cards in a grid layout.
 * Each card shows device info, sensor type, severity, message, and trigger value.
 * Data is pulled from alerts and devices tables.
 */
public class CustomerPanel extends JPanel {

    // Colors
    private static final Color DARK_MAROON = new Color(80, 15, 15);
    private static final Color BG_COLOR = new Color(245, 240, 240);
    private static final Color CARD_TOP = new Color(255, 255, 255);
    private static final Color CARD_BOTTOM = new Color(255, 235, 235);

    private static final Dimension PANEL_SIZE = new Dimension(1280, 720);

    // Store alert data
    private List<AlertCard> alertCards = new ArrayList<>();

    // Store logged-in user ID
    private int userId;

    public CustomerPanel(int userId) {
        this.userId = userId;
        setLayout(null);
        setPreferredSize(PANEL_SIZE);
        setBackground(BG_COLOR);

        // === Dashboard Tab Button (single tab) ===
        JButton dashboardTab = new JButton("Dashboard");
        dashboardTab.setFont(new Font("SansSerif", Font.BOLD, 16));
        dashboardTab.setFocusPainted(false);
        dashboardTab.setBackground(Color.WHITE);
        dashboardTab.setForeground(DARK_MAROON);
        dashboardTab.setBorder(BorderFactory.createLineBorder(DARK_MAROON, 2));
        dashboardTab.setBounds(5, 75, 145, 50);
        add(dashboardTab);

        // SENTINEL label
        JLabel sentinelLabel = new JLabel("SENTINEL");
        sentinelLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        sentinelLabel.setForeground(DARK_MAROON);
        sentinelLabel.setBounds(1056, 42, 220, 50);
        add(sentinelLabel);

        // Profile button
        JButton profileBtn = new JButton("👤 Profile");
        profileBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        profileBtn.setFocusPainted(false);
        profileBtn.setBackground(DARK_MAROON);
        profileBtn.setForeground(Color.WHITE);
        profileBtn.setBorder(BorderFactory.createLineBorder(DARK_MAROON, 2));
        profileBtn.setBounds(500, 85, 120, 40);
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBtn.addActionListener(e -> openProfileDialog());
        add(profileBtn);

        // Load alert cards from database
        loadAlertCards();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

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

        // Draw alert cards in grid layout.
        int cardWidth = 360;
        int cardHeight = 200;
        int startX = 60;
        int startY = 180;
        int gapX = 40;
        int gapY = 30;
        int cols = 3;

        for (int i = 0; i < alertCards.size(); i++) {
            int col, row, x, y;

            // First 6 cards in 2 rows of 3
            if (i < 6) {
                col = i % cols;
                row = i / cols;
                x = startX + col * (cardWidth + gapX);
                y = startY + row * (cardHeight + gapY);
            } else {
                // 7th card
                row = 2;
                col = 1; // Center column
                x = startX + col * (cardWidth + gapX);
                y = startY + row * (cardHeight + gapY);
            }

            drawAlertCard(g2, alertCards.get(i), x, y, cardWidth, cardHeight);
        }

        g2.dispose();
    }

    //Draw a single alert card with gradient background
    private void drawAlertCard(Graphics2D g2, AlertCard card, int x, int y, int width, int height) {
        // Card gradient background (white at top, light maroon at bottom)
        GradientPaint cardGradient = new GradientPaint(
                x, y, CARD_TOP,
                x, y + height, CARD_BOTTOM
        );
        g2.setPaint(cardGradient);
        g2.fillRoundRect(x, y, width, height, 15, 15);

        // Card border
        g2.setColor(DARK_MAROON);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, width, height, 15, 15);

        // Text content
        g2.setColor(DARK_MAROON);
        int textX = x + 15;
        int textY = y + 25;
        int lineHeight = 22;

        // Device name (bold, larger) - Microsoft PhagsPa
        g2.setFont(new Font("Microsoft PhagsPa", Font.BOLD, 16));
        g2.drawString("Device " + card.deviceName, textX, textY);
        textY += lineHeight + 3;

        // Sensor type - Microsoft PhagsPa
        g2.setFont(new Font("Microsoft PhagsPa", Font.PLAIN, 14));
        g2.drawString("Sensor_type: " + card.sensorType, textX, textY);
        textY += lineHeight + 8;

        // Severity status (bold, colored based on severity) - Microsoft PhagsPa
        g2.setFont(new Font("Microsoft PhagsPa", Font.BOLD, 15));
        Color severityColor = getSeverityColor(card.severity);
        g2.setColor(severityColor);
        g2.drawString(card.severity, textX, textY);
        textY += lineHeight + 3;

        // Message (wrapped if too long) - Microsoft PhagsPa
        g2.setColor(DARK_MAROON);
        g2.setFont(new Font("Microsoft PhagsPa", Font.PLAIN, 13));
        String[] messageLines = wrapText(card.message, width - 30, g2.getFontMetrics());
        for (String line : messageLines) {
            g2.drawString(line, textX, textY);
            textY += lineHeight - 2;
        }
        textY += 5;

        // Trigger value (bold numbers) - Microsoft PhagsPa
        g2.setFont(new Font("Microsoft PhagsPa", Font.PLAIN, 13));
        String triggerText = "The trigger value is ";
        g2.drawString(triggerText, textX, textY);

        int triggerTextWidth = g2.getFontMetrics().stringWidth(triggerText);
        g2.setFont(new Font("Microsoft PhagsPa", Font.BOLD, 13));
        g2.drawString(card.triggerValue + ".", textX + triggerTextWidth, textY);
    }

    //Get color based on severity
    private Color getSeverityColor(String severity) {
        if (severity == null) return DARK_MAROON;

        String sev = severity.toLowerCase();
        if (sev.contains("warning")) {
            return new Color(200, 120, 0); // Orange
        } else if (sev.contains("critical") || sev.contains("danger")) {
            return new Color(180, 0, 0); // Red
        } else if (sev.contains("info")) {
            return new Color(0, 100, 180); // Blue
        }
        return DARK_MAROON; // Default
    }

    //Wrap text to fit within a specified width
    private String[] wrapText(String text, int maxWidth, FontMetrics fm) {
        if (text == null || text.isEmpty()) {
            return new String[]{""};
        }

        List<String> lines = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
            if (fm.stringWidth(testLine) <= maxWidth) {
                if (currentLine.length() > 0) currentLine.append(" ");
                currentLine.append(word);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                    currentLine = new StringBuilder(word);
                } else {
                    lines.add(word);
                }
            }
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }

        // Limit to 2 lines for message
        if (lines.size() > 2) {
            String secondLine = lines.get(1);
            if (secondLine.length() > 30) {
                lines.set(1, secondLine.substring(0, 27) + "...");
            }
            return new String[]{lines.get(0), lines.get(1)};
        }

        return lines.toArray(new String[0]);
    }

    //Load alert cards from database
    private void loadAlertCards() {
        alertCards.clear();

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT a.alert_id, a.device_id, d.name as device_name, a.sensor_type, " +
                             "a.severity, a.message, a.trigger_value, a.is_resolved " +
                             "FROM alerts a " +
                             "LEFT JOIN devices d ON a.device_id = d.device_id " +
                             "WHERE a.is_resolved = 0 " +
                             "ORDER BY a.alert_id DESC " +
                             "LIMIT 7"); // Show max 7 cards (2 rows of 3, 1 centered on 3rd row)
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AlertCard card = new AlertCard();
                card.alertId = rs.getInt("alert_id");
                card.deviceId = rs.getInt("device_id");
                card.deviceName = rs.getString("device_name");
                card.sensorType = rs.getString("sensor_type");
                card.severity = rs.getString("severity");
                card.message = rs.getString("message");
                card.triggerValue = rs.getString("trigger_value");
                card.isResolved = rs.getInt("is_resolved");

                alertCards.add(card);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        repaint();
    }

    // Open profile dialog for updating personal information
    private void openProfileDialog() {
        JDialog profileDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Profile", true);
        profileDialog.setSize(500, 450);
        profileDialog.setLocationRelativeTo(this);
        profileDialog.setLayout(null);
        profileDialog.getContentPane().setBackground(BG_COLOR);

        // Title
        JLabel titleLabel = new JLabel("Update Personal Information", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(DARK_MAROON);
        titleLabel.setBounds(0, 20, 500, 30);
        profileDialog.add(titleLabel);

        // Load current user data
        String currentName = "";
        String currentEmail = "";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT name, email FROM users WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                currentName = rs.getString("name");
                currentEmail = rs.getString("email");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(profileDialog, "Error loading user data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Name field
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        nameLabel.setBounds(50, 80, 100, 30);
        profileDialog.add(nameLabel);

        JTextField nameField = new JTextField(currentName);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        nameField.setBounds(160, 80, 280, 35);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_MAROON, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        profileDialog.add(nameField);

        // Email field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        emailLabel.setBounds(50, 140, 100, 30);
        profileDialog.add(emailLabel);

        JTextField emailField = new JTextField(currentEmail);
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        emailField.setBounds(160, 140, 280, 35);
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_MAROON, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        profileDialog.add(emailField);

        // New Password field
        JLabel passwordLabel = new JLabel("New Password:");
        passwordLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passwordLabel.setBounds(50, 200, 150, 30);
        profileDialog.add(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passwordField.setBounds(160, 200, 280, 35);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_MAROON, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        profileDialog.add(passwordField);

        JLabel passwordHintLabel = new JLabel("(Leave blank to keep current password)");
        passwordHintLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        passwordHintLabel.setForeground(Color.GRAY);
        passwordHintLabel.setBounds(160, 235, 280, 20);
        profileDialog.add(passwordHintLabel);

        // Confirm Password field
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        confirmPasswordLabel.setBounds(40, 270, 150, 30);
        profileDialog.add(confirmPasswordLabel);

        JPasswordField confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        confirmPasswordField.setBounds(160, 270, 280, 35);
        confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_MAROON, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        profileDialog.add(confirmPasswordField);

        // Save button
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        saveBtn.setBackground(DARK_MAROON);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setBounds(100, 350, 140, 40);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPassword = new String(passwordField.getPassword()).trim();
            String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

            // Validation
            if (newName.isEmpty() || newEmail.isEmpty()) {
                JOptionPane.showMessageDialog(profileDialog, "Name and Email cannot be empty!",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check if passwords match (only if password is being changed)
            if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(profileDialog, "Passwords do not match!",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Update database
            try (Connection con = DB.getConnection()) {
                String sql;
                PreparedStatement ps;

                if (newPassword.isEmpty()) {
                    // Update without password
                    sql = "UPDATE users SET name = ?, email = ? WHERE user_id = ?";
                    ps = con.prepareStatement(sql);
                    ps.setString(1, newName);
                    ps.setString(2, newEmail);
                    ps.setInt(3, userId);
                } else {
                    // Update with password
                    sql = "UPDATE users SET name = ?, email = ?, password = ? WHERE user_id = ?";
                    ps = con.prepareStatement(sql);
                    ps.setString(1, newName);
                    ps.setString(2, newEmail);
                    ps.setString(3, newPassword);
                    ps.setInt(4, userId);
                }

                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(profileDialog, "Profile updated successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    profileDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(profileDialog, "Failed to update profile.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(profileDialog, "Database error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        profileDialog.add(saveBtn);

        // Cancel button
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        cancelBtn.setBackground(Color.GRAY);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setBounds(260, 350, 140, 40);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> profileDialog.dispose());
        profileDialog.add(cancelBtn);

        profileDialog.setVisible(true);
    }

    //Public method to refresh the dashboard
    public void refresh() {
        loadAlertCards();
    }

    //Inner class to hold alert card data
    private static class AlertCard {
        int alertId;
        int deviceId;
        String deviceName;
        String sensorType;
        String severity;
        String message;
        String triggerValue;
        int isResolved;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("SENTINEL - Dashboard");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            CustomerPanel panel = new CustomerPanel(1); // Test with userId = 1
            f.setContentPane(panel);
            f.setSize(PANEL_SIZE);
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}