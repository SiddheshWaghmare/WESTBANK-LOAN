package com.westbank.loan.controller;

import com.westbank.loan.dto.LoanApplicationResponse;
import com.westbank.loan.entity.LoanStatus;
import com.westbank.loan.service.LoanApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/clerk")
public class ClerkController {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @GetMapping("/loans")
    @PreAuthorize("hasAnyRole('CLERK', 'SUPERVISOR')")
    public ResponseEntity<List<LoanApplicationResponse>> getUnderConsiderationLoans() {
        List<LoanApplicationResponse> responses = 
                loanApplicationService.getLoanApplicationsByStatus(LoanStatus.UNDER_CONSIDERATION);
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/loans/{id}/process")
    @PreAuthorize("hasAnyRole('CLERK', 'SUPERVISOR')")
    public ResponseEntity<LoanApplicationResponse> processLoanApplication(@PathVariable Long id) {
        LoanApplicationResponse response = loanApplicationService.processLoanApplication(id);
        return ResponseEntity.ok(response);
    }
}
