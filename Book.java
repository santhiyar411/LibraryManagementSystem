// Book.java
public class Book {
    private int id;
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private int totalCopies;
    private int availableCopies;
    private String shelfLocation;
    
    public Book(int id, String title, String author, String isbn, String genre, 
                int totalCopies, int availableCopies, String shelfLocation) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.shelfLocation = shelfLocation;
    }
    
    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getGenre() { return genre; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public String getShelfLocation() { return shelfLocation; }
    
    // Setters
    public void setAvailableCopies(int availableCopies) { 
        this.availableCopies = availableCopies; 
    }
    
    @Override
    public String toString() {
        return title + " by " + author + " (" + genre + ")";
    }
}