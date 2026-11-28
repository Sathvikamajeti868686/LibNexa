package elib.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import elib.client.BookClient;
import elib.client.BookClient.BookResponse;
import elib.models.Borrow;
import elib.repository.BorrowRepository;

@Service
public class BorrowService {

    private final BorrowRepository borrowRepository;
    private final BookClient bookClient;

    public BorrowService(BorrowRepository borrowRepository, BookClient bookClient) {
        this.borrowRepository = borrowRepository;
        this.bookClient = bookClient;
    }

    // Create a new borrow and decrease available book copies
    public Borrow createBorrow(Borrow borrow) {

        BookResponse book = bookClient.getBookById(borrow.getBookId());

        if (book == null) {
            throw new RuntimeException("Book not found");
        }

        if (book.availableCopies() == null || book.availableCopies() <= 0) {
            throw new RuntimeException("Book is not available");
        }

        // Decrease available copies by 1
        bookClient.updateAvailability(borrow.getBookId(), -1);

        borrow.setBorrowDate(LocalDate.now());
        borrow.setDueDate(LocalDate.now().plusDays(14));
        borrow.setReturnDate(null);
        borrow.setStatus("BORROWED");

        return borrowRepository.save(borrow);
    }

    // Get all borrow records
    public List<Borrow> getAllBorrows() {
        return borrowRepository.findAll();
    }

    // Get borrow by ID
    public Borrow getBorrowById(Long id) {
        return borrowRepository.findById(id).orElse(null);
    }

    // Get borrows by user email
    public List<Borrow> getBorrowsByUser(String userEmail) {
        return borrowRepository.findByUserEmail(userEmail);
    }

    // Get borrows by book ID
    public List<Borrow> getBorrowsByBook(Long bookId) {
        return borrowRepository.findByBookId(bookId);
    }

    // Get borrows by status
    public List<Borrow> getBorrowsByStatus(String status) {
        return borrowRepository.findByStatus(status);
    }

    // Update borrow
    public Borrow updateBorrow(Long id, Borrow borrow) {

        Borrow existingBorrow = borrowRepository.findById(id).orElse(null);

        if (existingBorrow != null) {

            existingBorrow.setUserEmail(borrow.getUserEmail());
            existingBorrow.setBookId(borrow.getBookId());
            existingBorrow.setBorrowDate(borrow.getBorrowDate());
            existingBorrow.setDueDate(borrow.getDueDate());
            existingBorrow.setReturnDate(borrow.getReturnDate());
            existingBorrow.setStatus(borrow.getStatus());

            return borrowRepository.save(existingBorrow);
        }

        return null;
    }

    // Return a borrowed book and increase available copies
    public Borrow returnBook(Long id) {

        Borrow borrow = borrowRepository.findById(id).orElse(null);

        if (borrow == null) {
            return null;
        }

        // Prevent returning the same book more than once
        if ("RETURNED".equalsIgnoreCase(borrow.getStatus())) {
            throw new RuntimeException("Book has already been returned");
        }

        // Increase available copies by 1
        bookClient.updateAvailability(borrow.getBookId(), 1);

        borrow.setReturnDate(LocalDate.now());
        borrow.setStatus("RETURNED");

        return borrowRepository.save(borrow);
    }
}