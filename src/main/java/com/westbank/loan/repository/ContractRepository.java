package com.westbank.loan.repository;

import com.westbank.loan.entity.Contract;
import com.westbank.loan.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {
    Optional<Contract> findByLoanApplication(LoanApplication loanApplication);
    Optional<Contract> findByLoanApplicationId(Long loanApplicationId);
}
