// LibraryDataStructures.java
import java.util.*;

public class LibraryDataStructures {
    private Map<Integer, Book> booksMap;
    private TreeMap<String, List<Book>> booksByTitle;
    
    public LibraryDataStructures() {
        booksMap = new HashMap<>();
        booksByTitle = new TreeMap<>();
    }
    
    public void addBook(Book book) {
        booksMap.put(book.getId(), book);
        
        String title = book.getTitle().toLowerCase();
        booksByTitle.putIfAbsent(title, new ArrayList<>());
        booksByTitle.get(title).add(book);
    }
    
    public Book getBookById(int id) {
        return booksMap.get(id);
    }
    
    public List<Book> searchBooksByTitle(String title) {
        List<Book> results = new ArrayList<>();
        String searchTerm = title.toLowerCase();
        
        for (Map.Entry<String, List<Book>> entry : booksByTitle.entrySet()) {
            if (entry.getKey().contains(searchTerm)) {
                results.addAll(entry.getValue());
            }
        }
        return results;
    }
    
    public void removeBook(int id) {
        Book book = booksMap.remove(id);
        if (book != null) {
            String title = book.getTitle().toLowerCase();
            List<Book> books = booksByTitle.get(title);
            if (books != null) {
                books.removeIf(b -> b.getId() == id);
                if (books.isEmpty()) {
                    booksByTitle.remove(title);
                }
            }
        }
    }
    
    public List<Book> getAllBooks() {
        return new ArrayList<>(booksMap.values());
    }
    
    public void clear() {
        booksMap.clear();
        booksByTitle.clear();
    }
}