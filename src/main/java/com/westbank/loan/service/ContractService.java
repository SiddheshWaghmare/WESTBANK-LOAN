package com.westbank.loan.service;

import com.westbank.loan.entity.Contract;
import com.westbank.loan.entity.LoanApplication;
import com.westbank.loan.repository.ContractRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ContractService {

    @Autowired
    private ContractRepository contractRepository;

    public Contract createContract(LoanApplication loan, BigDecimal monthlyPayment) {
        Contract contract = new Contract();
        contract.setLoanApplication(loan);
        contract.setMonthlyPayment(monthlyPayment);
        contract.setCustomerSigned(false);
        contract.setManagerSigned(false);
        return contractRepository.save(contract);
    }

    public Contract getContractByLoanApplicationId(Long loanApplicationId) {
        return contractRepository.findByLoanApplicationId(loanApplicationId)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
    }

    public void customerSign(Long loanApplicationId) {
        Contract contract = getContractByLoanApplicationId(loanApplicationId);
        contract.setCustomerSigned(true);
        contract.setCustomerSignedAt(LocalDateTime.now());
        contractRepository.save(contract);
    }

    public void managerSign(Long loanApplicationId) {
        Contract contract = getContractByLoanApplicationId(loanApplicationId);
        contract.setManagerSigned(true);
        contract.setManagerSignedAt(LocalDateTime.now());
        contractRepository.save(contract);
    }
}
