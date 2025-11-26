
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
//import java.awt.event.*;
import java.sql.*;

public class AdminDashboard extends JFrame {
    private MainFrame parent;
    private int adminId;
    private JTabbedPane tabbedPane;
    private LibraryDataStructures dataStructures;
    
    public AdminDashboard(MainFrame parent, int adminId) {
        this.parent = parent;
        this.adminId = adminId;
        this.dataStructures = new LibraryDataStructures();
        initializeUI();
        loadBooksFromDatabase();
    }
    
    private void initializeUI() {
        setTitle("Admin Dashboard - Library Management System (Admin ID: " + adminId + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Add Book", createAddBookPanel());
        tabbedPane.addTab("View Books", createViewBooksPanel());
        tabbedPane.addTab("Search Books", createSearchBooksPanel());
        tabbedPane.addTab("Issued Books", createIssuedBooksPanel());
        
       
        JButton backButton = new JButton("Logout");
        backButton.setBackground(new Color(220, 20, 60));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            parent.setVisible(true);
            dispose();
        });
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(backButton, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(240, 248, 255));
        
       
        panel.add(createStatCard("Total Books", getTotalBooksCount(), Color.BLUE));
        panel.add(createStatCard("Total Users", getTotalUsersCount(), Color.GREEN));
        panel.add(createStatCard("Borrowed Books", getBorrowedBooksCount(), Color.ORANGE));
        panel.add(createStatCard("Available Books", getAvailableBooksCount(), Color.CYAN));
        
        return panel;
    }
    
    private JPanel createStatCard(String title, int count, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        JLabel countLabel = new JLabel(String.valueOf(count), JLabel.CENTER);
        countLabel.setFont(new Font("Arial", Font.BOLD, 36));
        countLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private int getTotalBooksCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM books")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }
    
    private int getTotalUsersCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'user'")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }
    
    private int getBorrowedBooksCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM transactions WHERE status = 'issued'")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }
    
    private int getAvailableBooksCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT SUM(available_copies) FROM books")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        }
    }
    
    private JPanel createAddBookPanel() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(240, 248, 255));
        
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField isbnField = new JTextField();
        JTextField genreField = new JTextField();
        JTextField copiesField = new JTextField();
        JTextField shelfField = new JTextField();
        
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Author:"));
        panel.add(authorField);
        panel.add(new JLabel("ISBN:"));
        panel.add(isbnField);
        panel.add(new JLabel("Genre:"));
        panel.add(genreField);
        panel.add(new JLabel("Total Copies:"));
        panel.add(copiesField);
        panel.add(new JLabel("Shelf Location:"));
        panel.add(shelfField);
        
        JButton addButton = new JButton("Add Book");
        addButton.setBackground(new Color(60, 179, 113));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> addBook(titleField, authorField, isbnField, genreField, copiesField, shelfField));
        
        panel.add(new JLabel());
        panel.add(addButton);
        
        return panel;
    }
    
    private void addBook(JTextField titleField, JTextField authorField, JTextField isbnField, 
                        JTextField genreField, JTextField copiesField, JTextField shelfField) {
        try {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String isbn = isbnField.getText().trim();
            String genre = genreField.getText().trim();
            String copiesText = copiesField.getText().trim();
            String shelf = shelfField.getText().trim();
            
            if (title.isEmpty() || author.isEmpty() || genre.isEmpty() || copiesText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int copies = Integer.parseInt(copiesText);
            if (copies <= 0) {
                JOptionPane.showMessageDialog(this, "Copies must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try (Connection conn = DatabaseHelper.getConnection()) {
                String sql = "INSERT INTO books (title, author, isbn, genre, total_copies, available_copies, shelf_location) VALUES (?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, title);
                pstmt.setString(2, author);
                pstmt.setString(3, isbn);
                pstmt.setString(4, genre);
                pstmt.setInt(5, copies);
                pstmt.setInt(6, copies);
                pstmt.setString(7, shelf);
                
                pstmt.executeUpdate();
                
               
                titleField.setText("");
                authorField.setText("");
                isbnField.setText("");
                genreField.setText("");
                copiesField.setText("");
                shelfField.setText("");
                
                JOptionPane.showMessageDialog(this, "Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBooksFromDatabase(); 
                
            } catch (SQLException ex) {
                if (ex.getMessage().contains("UNIQUE constraint failed")) {
                    JOptionPane.showMessageDialog(this, "ISBN already exists", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid number for copies", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createViewBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"ID", "Title", "Author", "ISBN", "Genre", "Total", "Available", "Shelf"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        
    
        loadBooksIntoTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        
       
        JButton deleteButton = new JButton("Delete Selected Book");
        deleteButton.setBackground(new Color(220, 20, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> deleteSelectedBook(table, model));
        
       
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadBooksIntoTable(model));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadBooksIntoTable(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM books ORDER BY title")) {
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getString("genre"),
                    rs.getInt("total_copies"),
                    rs.getInt("available_copies"),
                    rs.getString("shelf_location")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedBook(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int bookId = (int) model.getValueAt(selectedRow, 0);
        String bookTitle = (String) model.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete '" + bookTitle + "'?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseHelper.getConnection()) {
                // Check if book is currently issued
                String checkSql = "SELECT COUNT(*) FROM transactions WHERE book_id = ? AND status = 'issued'";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "Cannot delete book. It is currently issued to users.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String sql = "DELETE FROM books WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, bookId);
                pstmt.executeUpdate();
                
                model.removeRow(selectedRow);
                dataStructures.removeBook(bookId);
                JOptionPane.showMessageDialog(this, "Book deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting book: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private JPanel createSearchBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        
        searchPanel.add(new JLabel("Search by Title:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        String[] columns = {"ID", "Title", "Author", "Genre", "Available", "Shelf"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        
        searchButton.addActionListener(e -> searchBooks(searchField.getText().trim(), model));
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        return panel;
    }
    
    private void searchBooks(String query, DefaultTableModel model) {
        model.setRowCount(0);
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search term", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR genre LIKE ? ORDER BY title";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchTerm = "%" + query + "%";
            pstmt.setString(1, searchTerm);
            pstmt.setString(2, searchTerm);
            pstmt.setString(3, searchTerm);
            
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("genre"),
                    rs.getInt("available_copies"),
                    rs.getString("shelf_location")
                });
                count++;
            }
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "No books found matching: " + query, "Info", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createIssuedBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Transaction ID", "User", "Book Title", "Issue Date", "Due Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        
        loadIssuedBooksIntoTable(model);
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadIssuedBooksIntoTable(model));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(refreshButton);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadIssuedBooksIntoTable(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT t.id, u.username, b.title, t.issue_date, t.due_date, t.status " +
                        "FROM transactions t " +
                        "JOIN users u ON t.user_id = u.id " +
                        "JOIN books b ON t.book_id = b.id " +
                        "ORDER BY t.issue_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("title"),
                    rs.getString("issue_date"),
                    rs.getString("due_date"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading transactions: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadBooksFromDatabase() {
        dataStructures.clear();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM books")) {
            
            while (rs.next()) {
                Book book = new Book(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getString("genre"),
                    rs.getInt("total_copies"),
                    rs.getInt("available_copies"),
                    rs.getString("shelf_location")
                );
                dataStructures.addBook(book);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Method to use adminId for admin-specific operations
    public String getAdminUsername() {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT username FROM users WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("username");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Admin";
    }
}
