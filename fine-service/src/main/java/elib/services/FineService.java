package elib.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import elib.clients.BorrowClient;
import elib.clients.BorrowClient.BorrowResponse;
import elib.models.Fine;
import elib.repository.FineRepository;

@Service
public class FineService {

    private final FineRepository fineRepository;
    private final BorrowClient borrowClient;

    // Fine per overdue day
    private static final double FINE_PER_DAY = 10.0;

    public FineService(
            FineRepository fineRepository,
            BorrowClient borrowClient) {

        this.fineRepository = fineRepository;
        this.borrowClient = borrowClient;
    }

    // Calculate fine and prevent duplicate records
    public Fine calculateFine(Long borrowId) {

        // Check whether a fine already exists for this borrow
        List<Fine> existingFines =
                fineRepository.findByBorrowId(borrowId);

        if (!existingFines.isEmpty()) {
            return existingFines.get(0);
        }

        // Get borrow details from Borrow Service
        BorrowResponse borrow = borrowClient.getBorrowById(borrowId);

        if (borrow == null) {
            throw new RuntimeException("Borrow record not found");
        }

        LocalDate dueDate = borrow.dueDate();
        LocalDate returnDate = borrow.returnDate();

        // If the book has not been returned, calculate
        // the overdue period up to today's date
        if (returnDate == null) {
            returnDate = LocalDate.now();
        }

        long overdueDays = ChronoUnit.DAYS.between(
                dueDate,
                returnDate
        );

        // No fine if returned on or before the due date
        if (overdueDays < 0) {
            overdueDays = 0;
        }

        double fineAmount = overdueDays * FINE_PER_DAY;

        String status = fineAmount > 0 ? "UNPAID" : "NO_FINE";

        Fine fine = new Fine();

        fine.setBorrowId(borrow.id());
        fine.setUserEmail(borrow.userEmail());
        fine.setBookId(borrow.bookId());
        fine.setDueDate(borrow.dueDate());

        // Store the actual return date, not today's date
        // when the book has not yet been returned
        fine.setReturnDate(borrow.returnDate());

        fine.setOverdueDays((int) overdueDays);
        fine.setFineAmount(fineAmount);
        fine.setStatus(status);

        return fineRepository.save(fine);
    }

    // Get all fines
    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    // Get fine by ID
    public Fine getFineById(Long id) {
        return fineRepository.findById(id).orElse(null);
    }

    // Get fines by user
    public List<Fine> getFinesByUser(String userEmail) {
        return fineRepository.findByUserEmail(userEmail);
    }

    // Get fines by book
    public List<Fine> getFinesByBook(Long bookId) {
        return fineRepository.findByBookId(bookId);
    }

    // Get fine by borrow
    public List<Fine> getFinesByBorrow(Long borrowId) {
        return fineRepository.findByBorrowId(borrowId);
    }

    // Get fines by status
    public List<Fine> getFinesByStatus(String status) {
        return fineRepository.findByStatus(status);
    }

    // Mark fine as paid
    public Fine markFineAsPaid(Long id) {

        Fine fine = fineRepository.findById(id).orElse(null);

        if (fine != null) {

            if ("NO_FINE".equalsIgnoreCase(fine.getStatus())) {
                throw new RuntimeException("No fine payment is required");
            }

            if ("PAID".equalsIgnoreCase(fine.getStatus())) {
                return fine;
            }

            fine.setStatus("PAID");

            return fineRepository.save(fine);
        }

        return null;
    }
}