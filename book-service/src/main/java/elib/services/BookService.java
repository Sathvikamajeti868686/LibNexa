package elib.services;

import java.util.List;

import org.springframework.stereotype.Service;

import elib.models.Book;
import elib.repository.BookRepository;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Create a new book
    public Book addBook(Book book) {
        return bookRepository.save(book);
    }

    // Get all books
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // Get book by ID
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElse(null);
    }

    // Update book
    public Book updateBook(Long id, Book book) {

        Book existingBook = bookRepository.findById(id)
                .orElse(null);

        if (existingBook != null) {

            existingBook.setTitle(book.getTitle());
            existingBook.setAuthor(book.getAuthor());
            existingBook.setCategory(book.getCategory());
            existingBook.setIsbn(book.getIsbn());
            existingBook.setTotalCopies(book.getTotalCopies());
            existingBook.setAvailableCopies(book.getAvailableCopies());

            return bookRepository.save(existingBook);
        }

        return null;
    }

    // Delete book
    public boolean deleteBook(Long id) {

        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return true;
        }

        return false;
    }
    
    // Search books by title
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    // Search books by author
    public List<Book> searchByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    // Search books by category
    public List<Book> searchByCategory(String category) {
        return bookRepository.findByCategoryContainingIgnoreCase(category);
    }
    
    public Book updateAvailability(Long id, Integer change) {

        Book book = bookRepository.findById(id).orElse(null);

        if (book == null) {
            return null;
        }

        int currentAvailable = book.getAvailableCopies();

        int newAvailable = currentAvailable + change;

        if (newAvailable < 0) {
            throw new RuntimeException("No available copies");
        }

        if (newAvailable > book.getTotalCopies()) {
            throw new RuntimeException("Available copies cannot exceed total copies");
        }

        book.setAvailableCopies(newAvailable);

        return bookRepository.save(book);
    }
}