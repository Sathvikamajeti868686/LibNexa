package elib.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import elib.models.Borrow;
import elib.services.BorrowService;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    // Create a borrow record
    @PostMapping
    public ResponseEntity<Borrow> createBorrow(@RequestBody Borrow borrow) {
        Borrow savedBorrow = borrowService.createBorrow(borrow);
        return new ResponseEntity<>(savedBorrow, HttpStatus.CREATED);
    }

    // Get all borrow records
    @GetMapping
    public ResponseEntity<List<Borrow>> getAllBorrows() {
        return ResponseEntity.ok(borrowService.getAllBorrows());
    }

    // Get borrow record by ID
    @GetMapping("/{id}")
    public ResponseEntity<Borrow> getBorrowById(@PathVariable Long id) {

        Borrow borrow = borrowService.getBorrowById(id);

        if (borrow != null) {
            return ResponseEntity.ok(borrow);
        }

        return ResponseEntity.notFound().build();
    }

    // Get borrows by user email
    @GetMapping("/user/{email}")
    public ResponseEntity<List<Borrow>> getBorrowsByUser(
            @PathVariable String email) {

        return ResponseEntity.ok(
                borrowService.getBorrowsByUser(email)
        );
    }

    // Get borrows by book ID
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<Borrow>> getBorrowsByBook(
            @PathVariable Long bookId) {

        return ResponseEntity.ok(
                borrowService.getBorrowsByBook(bookId)
        );
    }

    // Get borrows by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Borrow>> getBorrowsByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                borrowService.getBorrowsByStatus(status)
        );
    }

    // Update borrow / return record
    @PutMapping("/{id}")
    public ResponseEntity<Borrow> updateBorrow(
            @PathVariable Long id,
            @RequestBody Borrow borrow) {

        Borrow updatedBorrow =
                borrowService.updateBorrow(id, borrow);

        if (updatedBorrow != null) {
            return ResponseEntity.ok(updatedBorrow);
        }

        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}/return")
    public ResponseEntity<Borrow> returnBook(@PathVariable Long id) {

        Borrow returnedBorrow = borrowService.returnBook(id);

        if (returnedBorrow != null) {
            return ResponseEntity.ok(returnedBorrow);
        }

        return ResponseEntity.notFound().build();
    }
}