// UserDashboard.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
//import java.awt.event.*;
import java.sql.*;
import java.util.Calendar;

public class UserDashboard extends JFrame {
    private MainFrame parent;
    private int userId;
    private JTabbedPane tabbedPane;
    
    public UserDashboard(MainFrame parent, int userId) {
        this.parent = parent;
        this.userId = userId;
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("User Dashboard - Library Management System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        // Create 3 main tabs
        tabbedPane.addTab("Browse & Search Books", createBrowseSearchPanel());
        tabbedPane.addTab("Issue & Return Books", createIssueReturnPanel());
        tabbedPane.addTab("My History", createHistoryPanel());
        
        // Back button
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
    
    private JPanel createBrowseSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(25);
        JButton searchButton = new JButton("Search by Title");
        JButton showAllButton = new JButton("Show All Books");
        
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        showAllButton.setBackground(new Color(60, 179, 113));
        showAllButton.setForeground(Color.WHITE);
        
        searchPanel.add(new JLabel("Search Book:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        
        // Books Table
        String[] columns = {"ID", "Title", "Author", "Genre", "Available", "Total", "Shelf Location"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable booksTable = new JTable(model);
        
        // Load all books initially
        loadAllBooksIntoTable(model);
        
        // Button actions
        searchButton.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                searchBooksByTitle(query, model);
            } else {
                JOptionPane.showMessageDialog(this, "Please enter book title to search");
            }
        });
        
        showAllButton.addActionListener(e -> loadAllBooksIntoTable(model));
        
        // Layout
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(booksTable), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createIssueReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Create split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        
        // Left side - Issue Books
        JPanel issuePanel = createIssuePanel();
        // Right side - Return Books
        JPanel returnPanel = createReturnPanel();
        
        splitPane.setLeftComponent(issuePanel);
        splitPane.setRightComponent(returnPanel);
        
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createIssuePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Issue Books"));
        
        // Search Panel for Issue
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        showAllButton.setBackground(new Color(60, 179, 113));
        showAllButton.setForeground(Color.WHITE);
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        
        // Available books table for issuing
        String[] issueColumns = {"ID", "Title", "Author", "Available Copies"};
        DefaultTableModel issueModel = new DefaultTableModel(issueColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable issueTable = new JTable(issueModel);
        loadAvailableBooksForIssue(issueModel);
        
        // Issue button
        JButton issueButton = new JButton("Issue Selected Book");
        issueButton.setBackground(new Color(60, 179, 113));
        issueButton.setForeground(Color.WHITE);
        issueButton.addActionListener(e -> {
            int selectedRow = issueTable.getSelectedRow();
            if (selectedRow != -1) {
                int bookId = Integer.parseInt(issueModel.getValueAt(selectedRow, 0).toString());
                String bookTitle = issueModel.getValueAt(selectedRow, 1).toString();
                issueBook(bookId, bookTitle, issueModel);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a book to issue");
            }
        });
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadAvailableBooksForIssue(issueModel));
        
        // Button actions for search
        searchButton.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                searchAvailableBooksByTitle(query, issueModel);
            } else {
                JOptionPane.showMessageDialog(this, "Please enter book title to search");
            }
        });
        
        showAllButton.addActionListener(e -> loadAvailableBooksForIssue(issueModel));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(issueButton);
        buttonPanel.add(refreshButton);
        
        // Layout for issue panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(issueTable), BorderLayout.CENTER);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Return Books"));
        
        // Search Panel for Return
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        showAllButton.setBackground(new Color(60, 179, 113));
        showAllButton.setForeground(Color.WHITE);
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        
        // Issued books table for returning
        String[] returnColumns = {"Book ID", "Title", "Issue Date", "Due Date"};
        DefaultTableModel returnModel = new DefaultTableModel(returnColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable returnTable = new JTable(returnModel);
        loadIssuedBooksForReturn(returnModel);
        
        // Return button
        JButton returnButton = new JButton("Return Selected Book");
        returnButton.setBackground(new Color(220, 20, 60));
        returnButton.setForeground(Color.WHITE);
        returnButton.addActionListener(e -> {
            int selectedRow = returnTable.getSelectedRow();
            if (selectedRow != -1) {
                int bookId = Integer.parseInt(returnModel.getValueAt(selectedRow, 0).toString());
                String bookTitle = returnModel.getValueAt(selectedRow, 1).toString();
                returnBook(bookId, bookTitle, returnModel);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a book to return");
            }
        });
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh List");
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadIssuedBooksForReturn(returnModel));
        
        // Button actions for search
        searchButton.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                searchIssuedBooksByTitle(query, returnModel);
            } else {
                JOptionPane.showMessageDialog(this, "Please enter book title to search");
            }
        });
        
        showAllButton.addActionListener(e -> loadIssuedBooksForReturn(returnModel));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);
        
        // Layout for return panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(returnTable), BorderLayout.CENTER);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Search Panel for History
        JPanel searchPanel = new JPanel(new FlowLayout());
        JTextField searchField = new JTextField(25);
        JButton searchButton = new JButton("Search History");
        JButton showAllButton = new JButton("Show All History");
        
        searchButton.setBackground(new Color(70, 130, 180));
        searchButton.setForeground(Color.WHITE);
        showAllButton.setBackground(new Color(60, 179, 113));
        showAllButton.setForeground(Color.WHITE);
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        
        // History table
        String[] columns = {"Book Title", "Author", "Issue Date", "Due Date", "Return Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable historyTable = new JTable(model);
        loadHistory(model);
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh History");
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadHistory(model));
        
        // Button actions for search
        searchButton.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                searchHistoryByTitle(query, model);
            } else {
                JOptionPane.showMessageDialog(this, "Please enter book title to search");
            }
        });
        
        showAllButton.addActionListener(e -> loadHistory(model));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(refreshButton);
        
        // Layout
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Database methods
    private void loadAllBooksIntoTable(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM books ORDER BY title")) {
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("genre"),
                    rs.getInt("available_copies"),
                    rs.getInt("total_copies"),
                    rs.getString("shelf_location")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage());
        }
    }
    
    private void searchBooksByTitle(String title, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT * FROM books WHERE title LIKE ? ORDER BY title";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + title + "%");
            
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("genre"),
                    rs.getInt("available_copies"),
                    rs.getInt("total_copies"),
                    rs.getString("shelf_location")
                });
                count++;
            }
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "No books found with title: " + title);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching books: " + e.getMessage());
        }
    }
    
    private void loadAvailableBooksForIssue(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT id, title, author, available_copies FROM books WHERE available_copies > 0 ORDER BY title")) {
            
            while (rs.next()) {
                int bookId = rs.getInt("id");
                // Check if user already has this book issued
                if (!hasUserIssuedBook(bookId)) {
                    model.addRow(new Object[]{
                        bookId,
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("available_copies")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading available books: " + e.getMessage());
        }
    }
    
    private void searchAvailableBooksByTitle(String title, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT id, title, author, available_copies FROM books WHERE title LIKE ? AND available_copies > 0 ORDER BY title";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + title + "%");
            
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                int bookId = rs.getInt("id");
                // Check if user already has this book issued
                if (!hasUserIssuedBook(bookId)) {
                    model.addRow(new Object[]{
                        bookId,
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("available_copies")
                    });
                    count++;
                }
            }
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "No available books found with title: " + title);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching available books: " + e.getMessage());
        }
    }
    
    private void loadIssuedBooksForReturn(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT t.book_id, b.title, t.issue_date, t.due_date " +
                        "FROM transactions t " +
                        "JOIN books b ON t.book_id = b.id " +
                        "WHERE t.user_id = ? AND t.status = 'issued' " +
                        "ORDER BY t.due_date";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("issue_date"),
                    rs.getString("due_date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading issued books: " + e.getMessage());
        }
    }
    
    private void searchIssuedBooksByTitle(String title, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT t.book_id, b.title, t.issue_date, t.due_date " +
                        "FROM transactions t " +
                        "JOIN books b ON t.book_id = b.id " +
                        "WHERE t.user_id = ? AND t.status = 'issued' AND b.title LIKE ? " +
                        "ORDER BY t.due_date";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, "%" + title + "%");
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("issue_date"),
                    rs.getString("due_date")
                });
                count++;
            }
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "No issued books found with title: " + title);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching issued books: " + e.getMessage());
        }
    }
    
    private void loadHistory(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT b.title, b.author, t.issue_date, t.due_date, t.return_date, t.status " +
                        "FROM transactions t " +
                        "JOIN books b ON t.book_id = b.id " +
                        "WHERE t.user_id = ? " +
                        "ORDER BY t.issue_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String returnDate = rs.getString("return_date");
                if (returnDate == null) {
                    returnDate = "Not returned";
                }
                
                model.addRow(new Object[]{
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("issue_date"),
                    rs.getString("due_date"),
                    returnDate,
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading history: " + e.getMessage());
        }
    }
    
    private void searchHistoryByTitle(String title, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT b.title, b.author, t.issue_date, t.due_date, t.return_date, t.status " +
                        "FROM transactions t " +
                        "JOIN books b ON t.book_id = b.id " +
                        "WHERE t.user_id = ? AND b.title LIKE ? " +
                        "ORDER BY t.issue_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, "%" + title + "%");
            ResultSet rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                String returnDate = rs.getString("return_date");
                if (returnDate == null) {
                    returnDate = "Not returned";
                }
                
                model.addRow(new Object[]{
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("issue_date"),
                    rs.getString("due_date"),
                    returnDate,
                    rs.getString("status")
                });
                count++;
            }
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "No history found with title: " + title);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error searching history: " + e.getMessage());
        }
    }
    
    // Issue/Return methods
    private void issueBook(int bookId, String bookTitle, DefaultTableModel model) {
        if (hasUserIssuedBook(bookId)) {
            JOptionPane.showMessageDialog(this, "You have already issued this book");
            return;
        }
        
        // Auto-issue without confirmation for 7 days
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            // Calculate due date (7 days from now)
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, 7);
            java.sql.Date dueDate = new java.sql.Date(cal.getTimeInMillis());
            
            // Insert transaction
            String transactionSql = "INSERT INTO transactions (user_id, book_id, due_date) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(transactionSql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, bookId);
            pstmt.setDate(3, dueDate);
            pstmt.executeUpdate();
            
            // Update available copies
            String updateSql = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ?";
            pstmt = conn.prepareStatement(updateSql);
            pstmt.setInt(1, bookId);
            pstmt.executeUpdate();
            
            conn.commit();
            
            JOptionPane.showMessageDialog(this, 
                "Book issued successfully!\n" +
                "Book: " + bookTitle + "\n" +
                "Due Date: " + dueDate);
            
            // Refresh the table
            loadAvailableBooksForIssue(model);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error issuing book: " + e.getMessage());
        }
    }
    
    private void returnBook(int bookId, String bookTitle, DefaultTableModel model) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            // Update transaction status
            String transactionSql = "UPDATE transactions SET status = 'returned', return_date = CURRENT_TIMESTAMP WHERE user_id = ? AND book_id = ? AND status = 'issued'";
            PreparedStatement pstmt = conn.prepareStatement(transactionSql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, bookId);
            pstmt.executeUpdate();
            
            // Update available copies
            String updateSql = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";
            pstmt = conn.prepareStatement(updateSql);
            pstmt.setInt(1, bookId);
            pstmt.executeUpdate();
            
            conn.commit();
            
            JOptionPane.showMessageDialog(this, "Book returned successfully: " + bookTitle);
            loadIssuedBooksForReturn(model); // Refresh the return table
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error returning book: " + e.getMessage());
        }
    }
    
    private boolean hasUserIssuedBook(int bookId) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND book_id = ? AND status = 'issued'";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, bookId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}