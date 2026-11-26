package com.library.repository;

import com.library.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findAllByOrderByIdDesc();
    List<Loan> findTop6ByOrderByIdDesc();
    long countByReturnedAtIsNull();
    long countByReturnedAtIsNullAndDueDateBefore(LocalDate date);
    long countByMemberIdAndReturnedAtIsNull(Long memberId);
    boolean existsByBookIdAndMemberIdAndReturnedAtIsNull(Long bookId, Long memberId);
    boolean existsByBookId(Long bookId);
    boolean existsByMemberId(Long memberId);
}
