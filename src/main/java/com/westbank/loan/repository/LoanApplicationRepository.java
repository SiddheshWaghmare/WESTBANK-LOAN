package com.westbank.loan.repository;

import com.westbank.loan.entity.LoanApplication;
import com.westbank.loan.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByStatus(LoanStatus status);
    List<LoanApplication> findByCustomerId(Long customerId);
    List<LoanApplication> findByStatusIn(List<LoanStatus> statuses);
}
