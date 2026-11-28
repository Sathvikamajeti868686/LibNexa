package elib.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "borrow-service")
public interface BorrowClient {

    @GetMapping("/api/borrows/{id}")
    BorrowResponse getBorrowById(@PathVariable("id") Long id);

    record BorrowResponse(
            Long id,
            String userEmail,
            Long bookId,
            java.time.LocalDate borrowDate,
            java.time.LocalDate dueDate,
            java.time.LocalDate returnDate,
            String status
    ) {}
}