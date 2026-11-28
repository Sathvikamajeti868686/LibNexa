package elib.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "book-service")
public interface BookClient {

    @GetMapping("/api/books/{id}")
    BookResponse getBookById(@PathVariable("id") Long id);

    @PutMapping("/api/books/{id}/availability")
    BookResponse updateAvailability(
            @PathVariable("id") Long id,
            @RequestParam("change") Integer change
    );

    record BookResponse(
            Long id,
            String title,
            String author,
            String category,
            String isbn,
            Integer totalCopies,
            Integer availableCopies
    ) {}
}