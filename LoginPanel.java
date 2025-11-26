// LoginPanel.java
import javax.swing.*;
import java.awt.*;
//import java.awt.event.*;
import java.sql.*;

public class LoginPanel extends JPanel {
    private MainFrame parent;
    private String role;
    private JTextField usernameField;
    private JPasswordField passwordField;
    
    public LoginPanel(MainFrame parent, String role) {
        this.parent = parent;
        this.role = role;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Header
        JLabel headerLabel = new JLabel(role.substring(0, 1).toUpperCase() + role.substring(1) + " Login", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBackground(new Color(240, 248, 255));
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 150, 50, 150));
        
        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        formPanel.add(userLabel);
        formPanel.add(usernameField);
        formPanel.add(passLabel);
        formPanel.add(passwordField);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(240, 248, 255));
        
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register New Account");
        JButton backButton = new JButton("Back");
        
        styleButton(loginButton, new Color(70, 130, 180));
        styleButton(registerButton, new Color(60, 179, 113));
        styleButton(backButton, new Color(220, 20, 60));
        
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> parent.showPanel("REGISTRATION"));
        backButton.addActionListener(e -> parent.showPanel("ROLE_SELECTION"));
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        
        add(headerLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int userId = rs.getInt("id");
                JOptionPane.showMessageDialog(this, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields
                usernameField.setText("");
                passwordField.setText("");
                
                if (role.equals("admin")) {
                    new AdminDashboard(parent, userId).setVisible(true);
                    SwingUtilities.getWindowAncestor(this).dispose();
                } else {
                    new UserDashboard(parent, userId).setVisible(true);
                    SwingUtilities.getWindowAncestor(this).dispose();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials or role mismatch", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}