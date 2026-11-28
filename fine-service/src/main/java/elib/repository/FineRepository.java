package elib.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import elib.models.Fine;

public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByUserEmail(String userEmail);

    List<Fine> findByBookId(Long bookId);

    List<Fine> findByBorrowId(Long borrowId);

    List<Fine> findByStatus(String status);
}