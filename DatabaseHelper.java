// DatabaseHelper.java
import java.sql.*;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:library.db";
    
    static {
        // Load the SQLite JDBC driver
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found");
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Users table
            String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "role TEXT NOT NULL, " +
                    "email TEXT, " +
                    "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)";
            
            // Books table
            String booksTable = "CREATE TABLE IF NOT EXISTS books (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "author TEXT NOT NULL, " +
                    "isbn TEXT UNIQUE, " +
                    "genre TEXT NOT NULL, " +
                    "total_copies INTEGER DEFAULT 1, " +
                    "available_copies INTEGER DEFAULT 1, " +
                    "shelf_location TEXT, " +
                    "added_date DATETIME DEFAULT CURRENT_TIMESTAMP)";
            
            // Transactions table
            String transactionsTable = "CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "book_id INTEGER NOT NULL, " +
                    "issue_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "due_date DATETIME, " +
                    "return_date DATETIME, " +
                    "status TEXT DEFAULT 'issued', " +
                    "FOREIGN KEY (user_id) REFERENCES users(id), " +
                    "FOREIGN KEY (book_id) REFERENCES books(id))";
            
            stmt.execute(usersTable);
            stmt.execute(booksTable);
            stmt.execute(transactionsTable);
            
            // Insert default admin user
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
            ResultSet rs = stmt.executeQuery(checkAdmin);
            if (rs.next() && rs.getInt(1) == 0) {
                String insertAdmin = "INSERT INTO users (username, password, role, email) VALUES ('admin', 'admin123', 'admin', 'admin@library.com')";
                stmt.execute(insertAdmin);
            }
            
            // Insert sample books
            String checkBooks = "SELECT COUNT(*) FROM books";
            rs = stmt.executeQuery(checkBooks);
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleBooks(conn);
            }
            
            System.out.println("Database initialized successfully!");
            
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
   private static void insertSampleBooks(Connection conn) throws SQLException {
    String[][] sampleBooks = {
        // Fiction (25 books)
        {"The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", "Fiction", "5", "A1"},
        {"To Kill a Mockingbird", "Harper Lee", "9780061120084", "Fiction", "3", "A2"},
        {"The Catcher in the Rye", "J.D. Salinger", "9780316769174", "Fiction", "3", "A3"},
        {"Lord of the Flies", "William Golding", "9780571056866", "Fiction", "2", "A4"},
        {"The Alchemist", "Paulo Coelho", "9780061122415", "Fiction", "4", "A5"},
        {"The Kite Runner", "Khaled Hosseini", "9781594631931", "Fiction", "4", "A6"},
        {"The Book Thief", "Markus Zusak", "9780375831003", "Fiction", "3", "A7"},
        {"Life of Pi", "Yann Martel", "9780156027328", "Fiction", "4", "A8"},
        {"The Secret Life of Bees", "Sue Monk Kidd", "9780142001745", "Fiction", "3", "A9"},
        {"The Help", "Kathryn Stockett", "9780399155345", "Fiction", "5", "A10"},
        {"Water for Elephants", "Sara Gruen", "9781565125605", "Fiction", "3", "A11"},
        {"The Night Circus", "Erin Morgenstern", "9780307744432", "Fiction", "4", "A12"},
        {"A Man Called Ove", "Fredrik Backman", "9781476738024", "Fiction", "4", "A13"},
        {"The Goldfinch", "Donna Tartt", "9780316055437", "Fiction", "3", "A14"},
        {"All the Light We Cannot See", "Anthony Doerr", "9781476746586", "Fiction", "4", "A15"},
        {"The Underground Railroad", "Colson Whitehead", "9780385542364", "Fiction", "3", "A16"},
        {"Little Fires Everywhere", "Celeste Ng", "9780735224292", "Fiction", "4", "A17"},
        {"Where the Crawdads Sing", "Delia Owens", "9780735219090", "Fiction", "5", "A18"},
        {"Normal People", "Sally Rooney", "9781984822178", "Fiction", "3", "A19"},
        {"The Vanishing Half", "Brit Bennett", "9780525536291", "Fiction", "4", "A20"},
        {"Anxious People", "Fredrik Backman", "9781501160837", "Fiction", "3", "A21"},
        {"The Midnight Library", "Matt Haig", "9780525559474", "Fiction", "5", "A22"},
        {"Klara and the Sun", "Kazuo Ishiguro", "9780593318171", "Fiction", "3", "A23"},
        {"The Invisible Life of Addie LaRue", "V.E. Schwab", "9780765387561", "Fiction", "4", "A24"},
        {"Project Hail Mary", "Andy Weir", "9780593135204", "Fiction", "4", "A25"},

        // Science Fiction (15 books)
        {"1984", "George Orwell", "9780451524935", "Science Fiction", "4", "B1"},
        {"Dune", "Frank Herbert", "9780441172719", "Science Fiction", "5", "B2"},
        {"Foundation", "Isaac Asimov", "9780553293357", "Science Fiction", "4", "B3"},
        {"Neuromancer", "William Gibson", "9780441569595", "Science Fiction", "3", "B4"},
        {"Ender's Game", "Orson Scott Card", "9780812550702", "Science Fiction", "4", "B5"},
        {"The Left Hand of Darkness", "Ursula K. Le Guin", "9780441478125", "Science Fiction", "3", "B6"},
        {"Snow Crash", "Neal Stephenson", "9780553380958", "Science Fiction", "3", "B7"},
        {"The Martian", "Andy Weir", "9780804139021", "Science Fiction", "5", "B8"},
        {"Ready Player One", "Ernest Cline", "9780307887443", "Science Fiction", "4", "B9"},
        {"The Three-Body Problem", "Liu Cixin", "9780765382030", "Science Fiction", "3", "B10"},
        {"Children of Time", "Adrian Tchaikovsky", "9781447273301", "Science Fiction", "3", "B11"},
        {"Artemis", "Andy Weir", "9780553448122", "Science Fiction", "4", "B12"},
        {"The Power", "Naomi Alderman", "9780316547614", "Science Fiction", "3", "B13"},
        {"Dark Matter", "Blake Crouch", "9781101904220", "Science Fiction", "4", "B14"},
        {"Recursion", "Blake Crouch", "9781524759780", "Science Fiction", "3", "B15"},

        // Fantasy (20 books)
        {"The Hobbit", "J.R.R. Tolkien", "9780547928227", "Fantasy", "4", "C1"},
        {"Harry Potter and the Sorcerer's Stone", "J.K. Rowling", "9780590353427", "Fantasy", "7", "C2"},
        {"The Name of the Wind", "Patrick Rothfuss", "9780756404741", "Fantasy", "4", "C3"},
        {"A Game of Thrones", "George R.R. Martin", "9780553103540", "Fantasy", "6", "C4"},
        {"The Way of Kings", "Brandon Sanderson", "9780765326355", "Fantasy", "4", "C5"},
        {"Mistborn: The Final Empire", "Brandon Sanderson", "9780765311788", "Fantasy", "5", "C6"},
        {"The Lies of Locke Lamora", "Scott Lynch", "9780553588941", "Fantasy", "3", "C7"},
        {"American Gods", "Neil Gaiman", "9780062059888", "Fantasy", "4", "C8"},
        {"The Fifth Season", "N.K. Jemisin", "9780316229296", "Fantasy", "3", "C9"},
        {"The Priory of the Orange Tree", "Samantha Shannon", "9781635570298", "Fantasy", "4", "C10"},
        {"The Poppy War", "R.F. Kuang", "9780062662569", "Fantasy", "3", "C11"},
        {"Six of Crows", "Leigh Bardugo", "9781627792127", "Fantasy", "5", "C12"},
        {"The City of Brass", "S.A. Chakraborty", "9780062678102", "Fantasy", "3", "C13"},
        {"The Bear and the Nightingale", "Katherine Arden", "9781101885966", "Fantasy", "4", "C14"},
        {"Uprooted", "Naomi Novik", "9780804179034", "Fantasy", "3", "C15"},
        {"The Night Circus", "Erin Morgenstern", "9780307744432", "Fantasy", "4", "C16"},
        {"Stardust", "Neil Gaiman", "9780061142024", "Fantasy", "3", "C17"},
        {"The Ocean at the End of the Lane", "Neil Gaiman", "9780062255655", "Fantasy", "4", "C18"},
        {"Good Omens", "Neil Gaiman & Terry Pratchett", "9780060853983", "Fantasy", "5", "C19"},
        {"Neverwhere", "Neil Gaiman", "9780060557812", "Fantasy", "3", "C20"},

        // Mystery/Thriller (15 books)
        {"The Da Vinci Code", "Dan Brown", "9780307474278", "Mystery", "5", "D1"},
        {"Gone Girl", "Gillian Flynn", "9780307588371", "Mystery", "4", "D2"},
        {"The Girl on the Train", "Paula Hawkins", "9781594633669", "Mystery", "5", "D3"},
        {"The Silent Patient", "Alex Michaelides", "9781250301697", "Mystery", "4", "D4"},
        {"Big Little Lies", "Liane Moriarty", "9780399587191", "Mystery", "3", "D5"},
        {"The Woman in the Window", "A.J. Finn", "9780062678416", "Mystery", "4", "D6"},
        {"Sharp Objects", "Gillian Flynn", "9780307341556", "Mystery", "3", "D7"},
        {"In the Woods", "Tana French", "9780143113492", "Mystery", "4", "D8"},
        {"The Cuckoo's Calling", "Robert Galbraith", "9780316206846", "Mystery", "5", "D9"},
        {"The No. 1 Ladies' Detective Agency", "Alexander McCall Smith", "9781400034772", "Mystery", "3", "D10"},
        {"The Thursday Murder Club", "Richard Osman", "9781984880963", "Mystery", "4", "D11"},
        {"One of Us Is Lying", "Karen M. McManus", "9781524714680", "Mystery", "3", "D12"},
        {"The Guest List", "Lucy Foley", "9780062868930", "Mystery", "4", "D13"},
        {"The Sanatorium", "Sarah Pearse", "9780593296677", "Mystery", "3", "D14"},
        {"Rock Paper Scissors", "Alice Feeney", "9781250266101", "Mystery", "4", "D15"},

        // Romance (10 books)
        {"Pride and Prejudice", "Jane Austen", "9780141439518", "Romance", "6", "E1"},
        {"The Notebook", "Nicholas Sparks", "9780553816719", "Romance", "5", "E2"},
        {"Outlander", "Diana Gabaldon", "9780440212560", "Romance", "4", "E3"},
        {"The Hating Game", "Sally Thorne", "9780062439598", "Romance", "3", "E4"},
        {"The Kiss Quotient", "Helen Hoang", "9780451490803", "Romance", "4", "E5"},
        {"Red, White & Royal Blue", "Casey McQuiston", "9781250316776", "Romance", "5", "E6"},
        {"The Bride Test", "Helen Hoang", "9780451490827", "Romance", "3", "E7"},
        {"The Unhoneymooners", "Christina Lauren", "9781501128035", "Romance", "4", "E8"},
        {"Beach Read", "Emily Henry", "9781984806734", "Romance", "3", "E9"},
        {"It Ends With Us", "Colleen Hoover", "9781501110368", "Romance", "5", "E10"},

        // Non-Fiction (15 books)
        {"Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "9780062316097", "Non-Fiction", "4", "F1"},
        {"Educated", "Tara Westover", "9780399590504", "Non-Fiction", "3", "F2"},
        {"Becoming", "Michelle Obama", "9781524763138", "Non-Fiction", "5", "F3"},
        {"The Subtle Art of Not Giving a F*ck", "Mark Manson", "9780062457714", "Non-Fiction", "4", "F4"},
        {"Atomic Habits", "James Clear", "9780735211292", "Non-Fiction", "6", "F5"},
        {"Thinking, Fast and Slow", "Daniel Kahneman", "9780374533557", "Non-Fiction", "3", "F6"},
        {"The Power of Habit", "Charles Duhigg", "9780812981605", "Non-Fiction", "4", "F7"},
        {"Quiet: The Power of Introverts", "Susan Cain", "9780307352156", "Non-Fiction", "3", "F8"},
        {"Born a Crime", "Trevor Noah", "9780399588174", "Non-Fiction", "4", "F9"},
        {"The Body Keeps the Score", "Bessel van der Kolk", "9780143127741", "Non-Fiction", "3", "F10"},
        {"Why We Sleep", "Matthew Walker", "9781501144318", "Non-Fiction", "4", "F11"},
        {"The Immortal Life of Henrietta Lacks", "Rebecca Skloot", "9781400052189", "Non-Fiction", "3", "F12"},
        {"Bad Blood", "John Carreyrou", "9781524731656", "Non-Fiction", "4", "F13"},
        {"Into the Wild", "Jon Krakauer", "9780385486804", "Non-Fiction", "3", "F14"},
        {"The Sixth Extinction", "Elizabeth Kolbert", "9780805092998", "Non-Fiction", "4", "F15"}
    };
    
    String sql = "INSERT INTO books (title, author, isbn, genre, total_copies, available_copies, shelf_location) VALUES (?, ?, ?, ?, ?, ?, ?)";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        for (String[] book : sampleBooks) {
            pstmt.setString(1, book[0]);
            pstmt.setString(2, book[1]);
            pstmt.setString(3, book[2]);
            pstmt.setString(4, book[3]);
            pstmt.setInt(5, Integer.parseInt(book[4]));
            pstmt.setInt(6, Integer.parseInt(book[4]));
            pstmt.setString(7, book[5]);
            pstmt.executeUpdate();
        }
    }
}
}