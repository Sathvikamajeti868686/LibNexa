package elib.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import elib.models.Fine;
import elib.services.FineService;

@RestController
@RequestMapping("/api/fines")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    // Calculate fine for a borrow
    @PostMapping("/calculate/{borrowId}")
    public ResponseEntity<Fine> calculateFine(
            @PathVariable Long borrowId) {

        Fine fine = fineService.calculateFine(borrowId);

        return new ResponseEntity<>(
                fine,
                HttpStatus.CREATED
        );
    }

    // Get all fines
    @GetMapping
    public ResponseEntity<List<Fine>> getAllFines() {
        return ResponseEntity.ok(
                fineService.getAllFines()
        );
    }

    // Get fine by ID
    @GetMapping("/{id}")
    public ResponseEntity<Fine> getFineById(
            @PathVariable Long id) {

        Fine fine = fineService.getFineById(id);

        if (fine != null) {
            return ResponseEntity.ok(fine);
        }

        return ResponseEntity.notFound().build();
    }

    // Get fines by user
    @GetMapping("/user/{email}")
    public ResponseEntity<List<Fine>> getFinesByUser(
            @PathVariable String email) {

        return ResponseEntity.ok(
                fineService.getFinesByUser(email)
        );
    }

    // Get fines by book
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<Fine>> getFinesByBook(
            @PathVariable Long bookId) {

        return ResponseEntity.ok(
                fineService.getFinesByBook(bookId)
        );
    }

    // Get fines by borrow
    @GetMapping("/borrow/{borrowId}")
    public ResponseEntity<List<Fine>> getFinesByBorrow(
            @PathVariable Long borrowId) {

        return ResponseEntity.ok(
                fineService.getFinesByBorrow(borrowId)
        );
    }

    // Get fines by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Fine>> getFinesByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                fineService.getFinesByStatus(status)
        );
    }

    // Mark fine as paid
    @PutMapping("/{id}/pay")
    public ResponseEntity<Fine> markFineAsPaid(
            @PathVariable Long id) {

        Fine fine = fineService.markFineAsPaid(id);

        if (fine != null) {
            return ResponseEntity.ok(fine);
        }

        return ResponseEntity.notFound().build();
    }
}