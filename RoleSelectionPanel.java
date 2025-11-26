// RoleSelectionPanel.java
import javax.swing.*;
import java.awt.*;
//import java.awt.event.*;

public class RoleSelectionPanel extends JPanel {
    private MainFrame parent;
    
    public RoleSelectionPanel(MainFrame parent) {
        this.parent = parent;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        // Header
        JLabel headerLabel = new JLabel("Library Management System", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        headerLabel.setForeground(new Color(25, 25, 112));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 100, 100, 100));
        buttonPanel.setBackground(new Color(240, 248, 255));
        
        JButton adminButton = createRoleButton("Admin", new Color(70, 130, 180));
        JButton userButton = createRoleButton("User", new Color(60, 179, 113));
        
        adminButton.addActionListener(e -> parent.showPanel("ADMIN_LOGIN"));
        userButton.addActionListener(e -> parent.showPanel("USER_LOGIN"));
        
        buttonPanel.add(adminButton);
        buttonPanel.add(userButton);
        
        add(headerLabel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }
    
    private JButton createRoleButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
}