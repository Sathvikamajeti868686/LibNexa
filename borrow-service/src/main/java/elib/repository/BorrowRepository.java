package elib.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import elib.models.Borrow;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {

    List<Borrow> findByUserEmail(String userEmail);

    List<Borrow> findByBookId(Long bookId);

    List<Borrow> findByStatus(String status);
}