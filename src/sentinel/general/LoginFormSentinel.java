package sentinel.general;

import sentinel.util.DB;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFormSentinel extends JFrame implements ActionListener {

    // Components
    private JTextField userTxt = new JTextField();
    private JPasswordField passTxt = new JPasswordField();
    private JButton loginBtn = new JButton("Login");
    private JButton cancelBtn = new JButton("Cancel");

    private Color maroon = new Color(102, 0, 0);
    private Color lightMaroon = new Color(140, 0, 0);

    public LoginFormSentinel() {
        setTitle("Sentinel - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600 , 400);
        setResizable(false); // ✅ fixed frame size
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- HEADER PANEL ----------
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(maroon);
        headerPanel.setPreferredSize(new Dimension(600, 100));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 20));

        // ✅ Load Sentinel logo with high-quality scaling
        try {
            java.net.URL logoURL = getClass().getResource("/sentinel/general/resources/Sentinel_logo.png");

            if (logoURL == null) {
                throw new Exception("Logo not found in resources!");
            }

            ImageIcon logoIcon = new ImageIcon(logoURL);
            JLabel logoLabel = new JLabel(logoIcon);
            headerPanel.add(logoLabel);

        } catch (Exception e) {
            System.out.println("⚠️ Logo error: " + e.getMessage());
            JLabel logoFallback = new JLabel("SENTINEL");
            logoFallback.setForeground(Color.WHITE);
            logoFallback.setFont(new Font("Poppins ", Font.BOLD, 30));
            headerPanel.add(logoFallback);
        }




        add(headerPanel, BorderLayout.NORTH);

        // ---------- MAIN PANEL ----------
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setLayout(null);

        JLabel userLabel = new JLabel("User Email");
        userLabel.setBounds(160, 80, 120, 25);
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        userTxt.setBounds(290, 80, 180, 30);
        userTxt.setFont(new Font("SansSerif", Font.PLAIN, 14));
        userTxt.setBorder(new LineBorder(lightMaroon, 2, true));

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(160, 130, 120, 25);
        passLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        passTxt.setBounds(290, 130, 180, 30);
        passTxt.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passTxt.setBorder(new LineBorder(lightMaroon, 2, true));

        // Buttons
        loginBtn.setBounds(200, 200, 90, 35);
        cancelBtn.setBounds(320, 200, 90, 35);

        styleButton(loginBtn);
        styleButton(cancelBtn);

        loginBtn.addActionListener(this);
        cancelBtn.addActionListener(this);

        mainPanel.add(userLabel);
        mainPanel.add(passLabel);
        mainPanel.add(userTxt);
        mainPanel.add(passTxt);
        mainPanel.add(loginBtn);
        mainPanel.add(cancelBtn);

        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    // ---------- BUTTON STYLING ----------
    private void styleButton(JButton button) {
        button.setBackground(maroon);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.PLAIN, 15));
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(maroon, 2, true));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(lightMaroon);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(maroon);
            }
        });
    }

    // ---------- LOGIN LOGIC ----------
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            String user = userTxt.getText().trim();
            String password = new String(passTxt.getPassword());

            if (user.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "User Email and Password are required!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection con = DB.getConnection()) {
                String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, user);
                pst.setString(2, password);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    String role = rs.getString("role");
                    int userId = rs.getInt("user_id");
                    new SentinelOptions(role, userId);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Email or Password", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == cancelBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, "Exit Sentinel Application?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) System.exit(0);
        }
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFormSentinel::new);
    }
}
