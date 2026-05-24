package com.westbank.loan.controller;

import com.westbank.loan.dto.LoanApplicationResponse;
import com.westbank.loan.entity.LoanStatus;
import com.westbank.loan.service.LoanApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/broker")
public class BrokerController {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @GetMapping("/loans")
    @PreAuthorize("hasRole('BROKER')")
    public ResponseEntity<List<LoanApplicationResponse>> getInitializedLoans() {
        List<LoanApplicationResponse> responses = 
                loanApplicationService.getLoanApplicationsByStatus(LoanStatus.INITIALIZED);
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/loans/{id}/accept")
    @PreAuthorize("hasRole('BROKER')")
    public ResponseEntity<LoanApplicationResponse> acceptLoanApplication(@PathVariable Long id) {
        LoanApplicationResponse response = loanApplicationService.acceptLoanApplication(id);
        return ResponseEntity.ok(response);
    }
}
