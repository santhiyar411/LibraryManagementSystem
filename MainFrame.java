// MainFrame.java
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    public MainFrame() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(240, 248, 255));
        
        // Add different panels
        mainPanel.add(new RoleSelectionPanel(this), "ROLE_SELECTION");
        mainPanel.add(new LoginPanel(this, "admin"), "ADMIN_LOGIN");
        mainPanel.add(new LoginPanel(this, "user"), "USER_LOGIN");
        mainPanel.add(new RegistrationPanel(this), "REGISTRATION");
        
        add(mainPanel);
        cardLayout.show(mainPanel, "ROLE_SELECTION");
    }
    
    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }
    
    public static void main(String[] args) {
        // Initialize database first
        DatabaseHelper.initializeDatabase();
        
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}