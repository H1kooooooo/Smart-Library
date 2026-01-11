package com.zjgsu.ljt.circulation_service.repository;

import com.zjgsu.ljt.circulation_service.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, String> {

    List<Loan> findByBookId(String bookId);
    List<Loan> findByUserId(String userId);
    List<Loan> findByStatus(Loan.LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.bookId = :bookId AND l.status = 'ACTIVE'")
    List<Loan> findActiveByBookId(@Param("bookId") String bookId);

    @Query("SELECT l FROM Loan l WHERE l.userId = :userId AND l.status = 'ACTIVE'")
    List<Loan> findActiveByUserId(@Param("userId") String userId);

    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.bookId = :bookId AND l.userId = :userId AND l.status = :status")
    boolean existsByBookIdAndUserIdAndStatus(
            @Param("bookId") String bookId,
            @Param("userId") String userId,
            @Param("status") Loan.LoanStatus status);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.bookId = :bookId AND l.status = 'ACTIVE'")
    int countActiveByBookId(@Param("bookId") String bookId);

    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.userId = :userId AND l.status = 'ACTIVE'")
    boolean hasActiveLoansByUserId(@Param("userId") String userId);

    @Query("SELECT l FROM Loan l WHERE l.status = 'OVERDUE'")
    List<Loan> findOverdueLoans();

    @Query("SELECT l FROM Loan l WHERE l.returnDate IS NULL AND l.dueDate < CURRENT_DATE")
    List<Loan> findLoansDueToday();
}
