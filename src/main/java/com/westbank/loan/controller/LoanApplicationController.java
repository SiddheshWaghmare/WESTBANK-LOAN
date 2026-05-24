package com.westbank.loan.controller;

import com.westbank.loan.dto.LoanApplicationRequest;
import com.westbank.loan.dto.LoanApplicationResponse;
import com.westbank.loan.entity.LoanStatus;
import com.westbank.loan.service.LoanApplicationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanApplicationController {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanApplicationResponse> createLoanApplication(
            @Valid @RequestBody LoanApplicationRequest request) {
        LoanApplicationResponse response = loanApplicationService.createLoanApplication(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<LoanApplicationResponse>> getMyLoanApplications() {
        List<LoanApplicationResponse> responses = loanApplicationService.getCustomerLoanApplications();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'BROKER', 'CLERK', 'SUPERVISOR', 'MANAGER')")
    public ResponseEntity<LoanApplicationResponse> getLoanApplicationById(@PathVariable Long id) {
        LoanApplicationResponse response = loanApplicationService.getLoanApplicationById(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/customer-sign")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanApplicationResponse> customerSignContract(
            @PathVariable Long id,
            @RequestParam boolean sign) {
        LoanApplicationResponse response = loanApplicationService.customerSignContract(id, sign);
        return ResponseEntity.ok(response);
    }
}
